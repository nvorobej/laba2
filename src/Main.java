import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

class User {
    private String username;
    private String password;
    private String role;

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }


    public String toFileString() {
        return String.format("%s|%s|%s", username, password, role);
    }


    public static User fromFileString(String line) {
        String[] parts = line.split("\\|");
        return new User(parts[0], parts[1], parts[2]);
    }
}

abstract class Track {
    protected String title;
    protected String artist;
    protected int duration;
    protected int id;

    public Track(String title, String artist, int duration) {
        this.title = title;
        this.artist = artist;
        this.duration = duration;
    }

    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }
    public int getDuration() { return duration; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public abstract String getType();

    // Абстрактные методы для текстового сохранения
    public abstract String toFileString();
    public abstract void fromFileString(String line);

    @Override
    public String toString() {
        return String.format("[%s] ID: %d | %s - %s | %d сек",
                getType(), id, artist, title, duration);
    }
}

class Song extends Track {
    private String genre;
    private String album;

    public Song(String title, String artist, int duration, String genre, String album) {
        super(title, artist, duration);
        this.genre = genre;
        this.album = album;
    }

    @Override
    public String getType() { return "Песня"; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    @Override
    public String toFileString() {
        return String.format("SONG|%d|%s|%s|%d|%s|%s",
                id, title, artist, duration, genre, album);
    }

    @Override
    public void fromFileString(String line) {
        String[] parts = line.split("\\|");
        this.id = Integer.parseInt(parts[1]);
        this.title = parts[2];
        this.artist = parts[3];
        this.duration = Integer.parseInt(parts[4]);
        this.genre = parts[5];
        this.album = parts[6];
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Жанр: %s | Альбом: %s", genre, album);
    }
}

class Album extends Track {
    private int year;
    private List<Song> songs;

    public Album(String title, String artist, int duration, int year) {
        super(title, artist, duration);
        this.year = year;
        this.songs = new ArrayList<>();
    }

    @Override
    public String getType() { return "Альбом"; }
    public List<Song> getSongs() { return songs; }
    public void addSong(Song song) { songs.add(song); }

    @Override
    public String toFileString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("ALBUM|%d|%s|%s|%d|%d|%d",
                id, title, artist, duration, year, songs.size()));

        for (Song song : songs) {
            sb.append("\n").append(song.toFileString());
        }
        return sb.toString();
    }

    @Override
    public void fromFileString(String line) {
        String[] parts = line.split("\\|");
        this.id = Integer.parseInt(parts[1]);
        this.title = parts[2];
        this.artist = parts[3];
        this.duration = Integer.parseInt(parts[4]);
        this.year = Integer.parseInt(parts[5]);
        // Песни загружаются отдельно
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Год: %d | Песен: %d", year, songs.size());
    }
}


class Podcast extends Track {
    private String host;
    private int episode;

    public Podcast(String title, String artist, int duration, String host, int episode) {
        super(title, artist, duration);
        this.host = host;
        this.episode = episode;
    }

    @Override
    public String getType() { return "Подкаст"; }

    @Override
    public String toFileString() {
        return String.format("PODCAST|%d|%s|%s|%d|%s|%d",
                id, title, artist, duration, host, episode);
    }

    @Override
    public void fromFileString(String line) {
        String[] parts = line.split("\\|");
        this.id = Integer.parseInt(parts[1]);
        this.title = parts[2];
        this.artist = parts[3];
        this.duration = Integer.parseInt(parts[4]);
        this.host = parts[5];
        this.episode = Integer.parseInt(parts[6]);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Ведущий: %s | Выпуск: %d", host, episode);
    }
}

//менеджер пользователей
class UserManager {
    private List<User> users;
    private User currentUser;
    private final String dataDir;
    private final String usersFile;

    public UserManager() {
        String userDir = System.getProperty("user.dir");
        this.dataDir = userDir + File.separator + "data";
        this.usersFile = dataDir + File.separator + "users.txt";

        this.users = new ArrayList<>();
        createDataDirectory();
        loadUsers();

        if (users.isEmpty()) {
            users.add(new User("admin", "admin123", "admin"));
            users.add(new User("user", "user123", "user"));
            saveUsers();
        }
    }

    private void createDataDirectory() {
        File directory = new File(dataDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }

    private void loadUsers() {
        File file = new File(usersFile);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(usersFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    users.add(User.fromFileString(line));
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка загрузки пользователей: " + e.getMessage());
        }
    }

    private void saveUsers() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(usersFile))) {
            for (User user : users) {
                writer.write(user.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Ошибка сохранения пользователей: " + e.getMessage());
        }
    }

    public boolean register(String username, String password, String role) {
        if (users.stream().anyMatch(u -> u.getUsername().equals(username))) {
            return false;
        }

        users.add(new User(username, password, role));
        saveUsers();
        return true;
    }

    public boolean login(String username, String password) {
        currentUser = users.stream()
                .filter(u -> u.getUsername().equals(username) && u.getPassword().equals(password))
                .findFirst()
                .orElse(null);

        return currentUser != null;
    }

    public User getCurrentUser() { return currentUser; }
    public boolean isAdmin() { return currentUser != null && "admin".equals(currentUser.getRole()); }
    public void logout() { currentUser = null; }
}

//менеджер музыкальной коллекции
class MusicManager {
    private List<Track> tracks;
    private int nextId;
    private final String dataDir;
    private final String musicFile;

    public MusicManager() {
        String userDir = System.getProperty("user.dir");
        this.dataDir = userDir + File.separator + "data";
        this.musicFile = dataDir + File.separator + "music_collection.txt";

        this.tracks = new ArrayList<>();
        this.nextId = 1;
        createDataDirectory();
        loadFromFile();
    }

    private void createDataDirectory() {
        File directory = new File(dataDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }

    public void addTrack(Track track) {
        track.setId(nextId++);
        tracks.add(track);
        System.out.println("Трек добавлен с ID: " + track.getId());
        saveToFile();
    }

    public void removeTrack(int id) {
        Track track = findById(id);
        if (track != null) {
            tracks.remove(track);
            System.out.println("Трек удален: " + track.getTitle());
            saveToFile();
        } else {
            System.out.println("Трек с ID " + id + " не найден");
        }
    }

    public void editArtist(int id, String newArtist) {
        Track track = findById(id);
        if (track != null) {
            String oldArtist = track.getArtist();
            track.setArtist(newArtist);
            System.out.println("Исполнитель изменен: " + oldArtist + " -> " + newArtist);
            saveToFile();
        } else {
            System.out.println("Трек не найден");
        }
    }

    public void editGenre(int id, String newGenre) {
        Track track = findById(id);
        if (track instanceof Song) {
            ((Song) track).setGenre(newGenre);
            System.out.println("Жанр изменен на: " + newGenre);
            saveToFile();
        } else {
            System.out.println("Трек не является песней или не найден");
        }
    }

    private Track findById(int id) {
        return tracks.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<Track> searchByTitle(String title) {
        return tracks.stream()
                .filter(t -> t.getTitle().toLowerCase().contains(title.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Track> searchByArtist(String artist) {
        return tracks.stream()
                .filter(t -> t.getArtist().toLowerCase().contains(artist.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Track> filterByType(Class<?> type) {
        return tracks.stream()
                .filter(type::isInstance)
                .collect(Collectors.toList());
    }

    public List<Track> filterByDuration(int maxDuration) {
        return tracks.stream()
                .filter(t -> t.getDuration() <= maxDuration)
                .collect(Collectors.toList());
    }

    public void sortByTitle() {
        tracks.sort(Comparator.comparing(Track::getTitle));
        System.out.println("Коллекция отсортирована по названию");
        saveToFile();
    }

    public void sortByArtist() {
        tracks.sort(Comparator.comparing(Track::getArtist));
        System.out.println("Коллекция отсортирована по исполнителю");
        saveToFile();
    }

    public void displayAll() {
        if (tracks.isEmpty()) {
            System.out.println("Коллекция пуста");
            return;
        }

        System.out.println("\n=== ВСЯ КОЛЛЕКЦИЯ ===");
        tracks.forEach(System.out::println);
        System.out.println("Всего треков: " + tracks.size());
    }

    public void showStatistics() {
        long songsCount = filterByType(Song.class).size();
        long albumsCount = filterByType(Album.class).size();
        long podcastsCount = filterByType(Podcast.class).size();

        System.out.println("\n=== СТАТИСТИКА ===");
        System.out.println("Песни: " + songsCount);
        System.out.println("Альбомы: " + albumsCount);
        System.out.println("Подкасты: " + podcastsCount);
        System.out.println("Всего: " + tracks.size());

        int totalDuration = tracks.stream().mapToInt(Track::getDuration).sum();
        System.out.println("Общая длительность: " + formatDuration(totalDuration));
    }

    private String formatDuration(int seconds) {
        int hours = seconds / 3600;
        int minutes = (seconds % 3600) / 60;
        int secs = seconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, secs);
    }

    private void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(musicFile))) {
            for (Track track : tracks) {
                writer.write(track.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        File file = new File(musicFile);
        if (!file.exists()) return;

        tracks.clear();
        int maxId = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(musicFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split("\\|");
                Track track = null;

                switch (parts[0]) {
                    case "SONG":
                        track = new Song("", "", 0, "", "");
                        track.fromFileString(line);
                        break;
                    case "ALBUM":
                        track = new Album("", "", 0, 0);
                        track.fromFileString(line);
                        break;
                    case "PODCAST":
                        track = new Podcast("", "", 0, "", 0);
                        track.fromFileString(line);
                        break;
                }

                if (track != null) {
                    tracks.add(track);
                    if (track.getId() > maxId) {
                        maxId = track.getId();
                    }
                }
            }

            nextId = maxId + 1;

        } catch (IOException e) {
            System.out.println("Ошибка при загрузке: " + e.getMessage());
        }
    }
}



class ConsoleMenu {
    private final MusicManager musicManager;
    private final UserManager userManager;
    private final Scanner scanner;

    public ConsoleMenu() {
        this.musicManager = new MusicManager();
        this.userManager = new UserManager();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        while (true) {
            if (userManager.getCurrentUser() == null) {
                showAuthMenu();
            } else {
                if (userManager.isAdmin()) {
                    showAdminMenu();
                } else {
                    showUserMenu();
                }
            }
        }
    }

    private void showAuthMenu() {
        System.out.println("\n=== МУЗЫКАЛЬНАЯ КОЛЛЕКЦИЯ ===");
        System.out.println("1. Войти в систему");
        System.out.println("2. Зарегистрироваться");
        System.out.println("0. Выйти из программы");

        int choice = readInt("Выберите действие: ");

        switch (choice) {
            case 1 -> login();
            case 2 -> register();
            case 0 -> {
                System.out.println("До свидания!");
                System.exit(0);
            }
            default -> System.out.println("Неверный выбор!");
        }

        System.out.println("\nНажмите Enter для продолжения...");
        scanner.nextLine();
    }

    private void login() {
        System.out.println("\n=== ВХОД В СИСТЕМУ ===");
        String username = readString("Логин: ");
        String password = readString("Пароль: ");

        if (userManager.login(username, password)) {
            System.out.println("Добро пожаловать, " + username + "!");
        } else {
            System.out.println("Неверный логин или пароль!");
        }
    }

    private void register() {
        System.out.println("\n=== РЕГИСТРАЦИЯ ===");
        String username = readString("Придумайте логин: ");
        String password = readString("Придумайте пароль: ");

        System.out.println("Выберите роль:");
        System.out.println("1. Обычный пользователь");
        System.out.println("2. Администратор");
        int roleChoice = readInt("Ваш выбор: ");

        String role = (roleChoice == 2) ? "admin" : "user";

        if (userManager.register(username, password, role)) {
            System.out.println("Регистрация успешна! Теперь можете войти.");
        } else {
            System.out.println("Пользователь с таким логином уже существует!");
        }
    }

    private void showUserMenu() {
        System.out.println("\n=== МУЗЫКАЛЬНАЯ КОЛЛЕКЦИЯ - ПОЛЬЗОВАТЕЛЬ [" +
                userManager.getCurrentUser().getUsername() + "] ===");
        System.out.println("1.  Просмотреть коллекцию");
        System.out.println("2.  Поиск по названию");
        System.out.println("3.  Поиск по исполнителю");
        System.out.println("4.  Фильтр по типу");
        System.out.println("5.  Фильтр по длительности");
        System.out.println("6.  Сортировка по названию");
        System.out.println("7.  Сортировка по исполнителю");
        System.out.println("8.  Статистика");
        System.out.println("9.  Выйти из аккаунта");
        System.out.println("0.  Выйти из программы");

        int choice = readInt("Выберите действие: ");

        switch (choice) {
            case 1 -> musicManager.displayAll();
            case 2 -> searchByTitle();
            case 3 -> searchByArtist();
            case 4 -> filterByType();
            case 5 -> filterByDuration();
            case 6 -> musicManager.sortByTitle();
            case 7 -> musicManager.sortByArtist();
            case 8 -> musicManager.showStatistics();
            case 9 -> {
                userManager.logout();
                System.out.println("Выход из аккаунта");
            }
            case 0 -> {
                System.out.println("До свидания!");
                System.exit(0);
            }
            default -> System.out.println("Неверный выбор!");
        }

        System.out.println("\nНажмите Enter для продолжения...");
        scanner.nextLine();
    }

    private void showAdminMenu() {
        System.out.println("\n=== МУЗЫКАЛЬНАЯ КОЛЛЕКЦИЯ - АДМИНИСТРАТОР [" +
                userManager.getCurrentUser().getUsername() + "] ===");
        System.out.println("1.  Добавить песню");
        System.out.println("2.  Добавить альбом");
        System.out.println("3.  Добавить подкаст");
        System.out.println("4.  Просмотреть коллекцию");
        System.out.println("5.  Удалить запись");
        System.out.println("6.  Редактировать исполнителя");
        System.out.println("7.  Редактировать жанр песни");
        System.out.println("8.  Поиск по названию");
        System.out.println("9.  Поиск по исполнителю");
        System.out.println("10. Фильтр по типу");
        System.out.println("11. Фильтр по длительности");
        System.out.println("12. Сортировка по названию");
        System.out.println("13. Сортировка по исполнителю");
        System.out.println("14. Статистика");
        System.out.println("15. Выйти из аккаунта");
        System.out.println("0.  Выйти из программы");

        int choice = readInt("Выберите действие: ");

        switch (choice) {
            case 1 -> addSong();
            case 2 -> addAlbum();
            case 3 -> addPodcast();
            case 4 -> musicManager.displayAll();
            case 5 -> removeTrack();
            case 6 -> editArtist();
            case 7 -> editGenre();
            case 8 -> searchByTitle();
            case 9 -> searchByArtist();
            case 10 -> filterByType();
            case 11 -> filterByDuration();
            case 12 -> musicManager.sortByTitle();
            case 13 -> musicManager.sortByArtist();
            case 14 -> musicManager.showStatistics();
            case 15 -> {
                userManager.logout();
                System.out.println("Выход из аккаунта");
            }
            case 0 -> {
                System.out.println("До свидания!");
                System.exit(0);
            }
            default -> System.out.println("Неверный выбор!");
        }

        System.out.println("\nНажмите Enter для продолжения...");
        scanner.nextLine();
    }

    private void addSong() {
        System.out.println("\n=== ДОБАВЛЕНИЕ ПЕСНИ ===");
        String title = readString("Название: ");
        String artist = readString("Исполнитель: ");
        int duration = readInt("Длительность (сек): ");
        String genre = readString("Жанр: ");
        String album = readString("Альбом: ");

        Song song = new Song(title, artist, duration, genre, album);
        musicManager.addTrack(song);
    }

    private void addAlbum() {
        System.out.println("\n=== ДОБАВЛЕНИЕ АЛЬБОМА ===");
        String title = readString("Название альбома: ");
        String artist = readString("Исполнитель: ");
        int duration = readInt("Общая длительность (сек): ");
        int year = readInt("Год выпуска: ");

        Album album = new Album(title, artist, duration, year);

        while (true) {
            System.out.print("Добавить песню в альбом? (да/нет): ");
            String answer = scanner.nextLine();
            if (!answer.equalsIgnoreCase("да")) break;

            String songTitle = readString("Название песни: ");
            int songDuration = readInt("Длительность песни (сек): ");
            String songGenre = readString("Жанр: ");

            Song song = new Song(songTitle, artist, songDuration, songGenre, title);
            album.addSong(song);
        }

        musicManager.addTrack(album);
    }

    private void addPodcast() {
        System.out.println("\n=== ДОБАВЛЕНИЕ ПОДКАСТА ===");
        String title = readString("Название: ");
        String artist = readString("Автор: ");
        int duration = readInt("Длительность (сек): ");
        String host = readString("Ведущий: ");
        int episode = readInt("Номер выпуска: ");

        Podcast podcast = new Podcast(title, artist, duration, host, episode);
        musicManager.addTrack(podcast);
    }

    private void removeTrack() {
        System.out.println("\n=== УДАЛЕНИЕ ЗАПИСИ ===");
        int id = readInt("ID записи для удаления: ");
        musicManager.removeTrack(id);
    }

    private void editArtist() {
        System.out.println("\n=== РЕДАКТИРОВАНИЕ ИСПОЛНИТЕЛЯ ===");
        int id = readInt("ID записи: ");
        String newArtist = readString("Новый исполнитель: ");
        musicManager.editArtist(id, newArtist);
    }

    private void editGenre() {
        System.out.println("\n=== РЕДАКТИРОВАНИЕ ЖАНРА ===");
        int id = readInt("ID песни: ");
        String newGenre = readString("Новый жанр: ");
        musicManager.editGenre(id, newGenre);
    }

    private void searchByTitle() {
        System.out.println("\n=== ПОИСК ПО НАЗВАНИЮ ===");
        String query = readString("Введите название: ");
        List<Track> results = musicManager.searchByTitle(query);
        printSearchResults(results);
    }

    private void searchByArtist() {
        System.out.println("\n=== ПОИСК ПО ИСПОЛНИТЕЛЮ ===");
        String query = readString("Введите исполнителя: ");
        List<Track> results = musicManager.searchByArtist(query);
        printSearchResults(results);
    }

    private void printSearchResults(List<Track> results) {
        if (results.isEmpty()) {
            System.out.println("Ничего не найдено");
        } else {
            System.out.println("Найдено записей: " + results.size());
            results.forEach(System.out::println);
        }
    }

    private void filterByType() {
        System.out.println("\n=== ФИЛЬТР ПО ТИПУ ===");
        System.out.println("1. Песни");
        System.out.println("2. Альбомы");
        System.out.println("3. Подкасты");
        int choice = readInt("Выберите тип: ");

        List<Track> results;
        String typeName;

        switch (choice) {
            case 1 -> {
                results = musicManager.filterByType(Song.class);
                typeName = "Песни";
            }
            case 2 -> {
                results = musicManager.filterByType(Album.class);
                typeName = "Альбомы";
            }
            case 3 -> {
                results = musicManager.filterByType(Podcast.class);
                typeName = "Подкасты";
            }
            default -> {
                System.out.println("Неверный выбор");
                return;
            }
        }

        if (results.isEmpty()) {
            System.out.println(typeName + " не найдены");
        } else {
            System.out.println("Найдено " + typeName + ": " + results.size());
            results.forEach(System.out::println);
        }
    }

    private void filterByDuration() {
        System.out.println("\n=== ФИЛЬТР ПО ДЛИТЕЛЬНОСТИ ===");
        int maxDuration = readInt("Максимальная длительность (сек): ");
        List<Track> results = musicManager.filterByDuration(maxDuration);

        if (results.isEmpty()) {
            System.out.println("Записи не найдены");
        } else {
            System.out.println("Найдено записей: " + results.size());
            results.forEach(System.out::println);
        }
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Введите число!");
            }
        }
    }
}

class Main {
    public static void main(String... ignored) {
        ConsoleMenu menu = new ConsoleMenu();
        menu.start();
    }
}
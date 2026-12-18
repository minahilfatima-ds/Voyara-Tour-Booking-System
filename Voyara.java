import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class Voyara extends JFrame {

    // =========================================================================
    // THEME PALETTE (Navy / Teal / Gold / Soft Clean Surfaces)
    // =========================================================================
    static final Color NAVY_HERO    = new Color(8, 34, 51);
    static final Color NAVY_CARD    = new Color(16, 48, 70);
    static final Color TEAL_DARK    = new Color(15, 112, 132);
    static final Color TEAL_LIGHT   = new Color(62, 144, 156);
    static final Color GREEN_MUTED  = new Color(86, 136, 102);
    static final Color GOLD_ACCENT  = new Color(235, 174, 52);
    static final Color BG_LIGHT     = new Color(242, 245, 248);
    static final Color WHITE        = Color.WHITE;
    static final Color TEXT_DARK    = new Color(24, 42, 56);
    static final Color TEXT_MUTED   = new Color(98, 114, 128);
    static final Color BORDER_SOFT  = new Color(220, 227, 233);
    static final Color WARN_RED     = new Color(168, 46, 46);

    static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD, 22);
    static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font FONT_SECTION  = new Font("Segoe UI", Font.BOLD, 15);
    static final Font FONT_BODY     = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font FONT_BOLD     = new Font("Segoe UI", Font.BOLD, 13);
    static final Font FONT_BTN      = new Font("Segoe UI", Font.BOLD, 12);

    static final String CURRENT_DATE = java.time.LocalDate.now().toString();

    // =========================================================================
    // CUSTOM DATA STRUCTURES (NO java.util Collections)
    // =========================================================================
    static class AccountNode {
        int id;
        String username;
        String password;
        String role;        // "Admin", "Tourist", "Company"
        String licenseNo;
        boolean approved;
        boolean flagged;
        String flagReason;
        AccountNode next;

        AccountNode(int id, String username, String password, String role, String licenseNo, boolean approved) {
            this.id = id;
            this.username = username;
            this.password = password;
            this.role = role;
            this.licenseNo = licenseNo;
            this.approved = approved;
            this.flagged = false;
            this.flagReason = "Normal";
        }
    }

    static class PackageNode {
        int id;
        String destination;
        int days;
        double basePrice;
        String hotelName;
        String facilities;
        String tripDate;
        String tourType;
        String pickupPoint;
        String companyName;
        int companyId;
        PackageNode next;

        PackageNode(int id, String destination, int days, double basePrice, String hotelName,
                    String facilities, String tripDate, String tourType, String pickupPoint,
                    String companyName, int companyId) {
            this.id = id;
            this.destination = destination;
            this.days = days;
            this.basePrice = basePrice;
            this.hotelName = hotelName;
            this.facilities = facilities;
            this.tripDate = tripDate;
            this.tourType = tourType;
            this.pickupPoint = pickupPoint;
            this.companyName = companyName;
            this.companyId = companyId;
        }
    }

    static class BookingNode {
        int id;
        String touristName;
        String destination;
        String date;
        String companyName;
        String transportMode;
        int persons;
        double totalPrice;
        BookingNode next;

        BookingNode(int id, String touristName, String destination, String date,
                    String companyName, String transportMode, int persons, double totalPrice) {
            this.id = id;
            this.touristName = touristName;
            this.destination = destination;
            this.date = date;
            this.companyName = companyName;
            this.transportMode = transportMode;
            this.persons = persons;
            this.totalPrice = totalPrice;
        }
    }

    static class RequestNode {
        int id;
        String touristName;
        String companyName;
        String destination;
        String travelDate;
        String tourType;
        String pickupPoint;
        RequestNode next;

        RequestNode(int id, String touristName, String companyName, String destination,
                    String travelDate, String tourType, String pickupPoint) {
            this.id = id;
            this.touristName = touristName;
            this.companyName = companyName;
            this.destination = destination;
            this.travelDate = travelDate;
            this.tourType = tourType;
            this.pickupPoint = pickupPoint;
        }
    }

    static class ReviewNode {
        String touristName;
        String companyName;
        int stars;
        String feedback;
        ReviewNode next;

        ReviewNode(String touristName, String companyName, int stars, String feedback) {
            this.touristName = touristName;
            this.companyName = companyName;
            this.stars = stars;
            this.feedback = feedback;
        }
    }

    static class CompanyRankItem {
        AccountNode company;
        double avgRating;
        int reviewCount;

        CompanyRankItem(AccountNode company, double avgRating, int reviewCount) {
            this.company = company;
            this.avgRating = avgRating;
            this.reviewCount = reviewCount;
        }
    }

    // =========================================================================
    // HEADS & STATE
    // =========================================================================
    AccountNode accountsHead = null;
    PackageNode packagesHead = null;
    BookingNode bookingsHead = null;
    RequestNode queueFront = null;
    RequestNode queueRear = null;
    ReviewNode stackTop = null;

    int nextAccountId = 1;
    int nextPackageId = 101;
    int nextBookingId = 1;
    int nextRequestId = 1;

    AccountNode currentUser = null;
    JPanel contentArea;
    JButton navLoginBtn;

    public Voyara() {
        seedData();

        setTitle("Voyara — Tourism Marketplace");
        setSize(1180, 760);
        setMinimumSize(new Dimension(960, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_LIGHT);

        add(createNavbar(), BorderLayout.NORTH);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(BG_LIGHT);
        add(contentArea, BorderLayout.CENTER);

        showHomePage();
    }

    private void seedData() {
        insertAccount("admin", "admin123", "Admin", "ADMIN-01", true);
        insertAccount("minahil", "1234", "Tourist", "", true);
        insertAccount("fiza", "1234", "Tourist", "", true);
        insertAccount("suspicious_user", "1234", "Tourist", "", true);

        insertAccount("Northern Trails", "1234", "Company", "LIC-101", true);
        insertAccount("Peak Explorer", "1234", "Company", "LIC-102", true);
        insertAccount("Valley Hoppers", "1234", "Company", "LIC-103", false);

        insertPackage("Hunza Valley", 5, 32000, "Hunza Serena View Hotel",
                "Breakfast, Sightseeing, Heating", "2026-12-26", "Within Country",
                "Lahore Thokar Niaz Baig", "Northern Trails");
        insertPackage("Skardu", 6, 42000, "Shangrila & Kachura Resort",
                "Resort Stay, Meals, Boating", "2026-12-28", "Within Country",
                "Islamabad Faizabad", "Peak Explorer");
        insertPackage("Swat", 4, 24000, "Malam Jabba Pine Hotel",
                "Hotel, Breakfast, Tour Guide", "2026-12-30", "Within Country",
                "Lahore Kalma Chowk", "Northern Trails");

        insertBooking("minahil", "Hunza Valley", "2026-12-26", "Northern Trails", "Jeep", 2, (32000 + 7000) * 2);

        enqueueRequest("minahil", "Northern Trails", "Naran Kaghan", "2027-01-12", "Within Country", "Lahore");
        enqueueRequest("fiza", "Northern Trails", "Murree", "2026-11-10", "Within Country", "Lahore");

        pushReview("minahil", "Northern Trails", 5, "Very happy! Punctual guide, clean transport, great hotel.");
        pushReview("fiza", "Northern Trails", 5, "Loved the trip planning and hospitality.");
        pushReview("minahil", "Peak Explorer", 4, "Good Skardu trip, smooth coordination.");
        pushReview("suspicious_user", "Peak Explorer", 1, "Low rating entry for review audit.");
    }

    // =========================================================================
    // DATA STRUCTURE OPERATIONS
    // =========================================================================
    private AccountNode insertAccount(String username, String password, String role, String licenseNo, boolean approved) {
        AccountNode node = new AccountNode(nextAccountId++, username, password, role, licenseNo, approved);
        if (accountsHead == null) {
            accountsHead = node;
        } else {
            AccountNode curr = accountsHead;
            while (curr.next != null) curr = curr.next;
            curr.next = node;
        }
        return node;
    }

    private AccountNode findAccountById(int id) {
        AccountNode curr = accountsHead;
        while (curr != null) {
            if (curr.id == id) return curr;
            curr = curr.next;
        }
        return null;
    }

    private AccountNode authenticate(String username, String password, String role) {
        AccountNode curr = accountsHead;
        while (curr != null) {
            if (curr.username.equalsIgnoreCase(username)
                    && curr.password.equals(password)
                    && curr.role.equalsIgnoreCase(role)) {
                return curr;
            }
            curr = curr.next;
        }
        return null;
    }

    private boolean isApprovedCompany(String companyName) {
        AccountNode curr = accountsHead;
        while (curr != null) {
            if (curr.role.equals("Company") && curr.username.equalsIgnoreCase(companyName)) {
                return curr.approved;
            }
            curr = curr.next;
        }
        return false;
    }

    private int getCompanyIdByName(String companyName) {
        AccountNode curr = accountsHead;
        while (curr != null) {
            if (curr.role.equals("Company") && curr.username.equalsIgnoreCase(companyName)) {
                return curr.id;
            }
            curr = curr.next;
        }
        return -1;
    }

    private boolean deleteCompanyAndPackages(int companyId) {
        AccountNode target = findAccountById(companyId);
        if (target == null || !target.role.equals("Company")) return false;

        while (packagesHead != null && packagesHead.companyId == companyId) {
            packagesHead = packagesHead.next;
        }
        PackageNode pCurr = packagesHead;
        while (pCurr != null && pCurr.next != null) {
            if (pCurr.next.companyId == companyId) {
                pCurr.next = pCurr.next.next;
            } else {
                pCurr = pCurr.next;
            }
        }

        if (accountsHead.id == companyId) {
            accountsHead = accountsHead.next;
            return true;
        }
        AccountNode aCurr = accountsHead;
        while (aCurr.next != null) {
            if (aCurr.next.id == companyId) {
                aCurr.next = aCurr.next.next;
                return true;
            }
            aCurr = aCurr.next;
        }
        return false;
    }

    private void insertPackage(String destination, int days, double basePrice, String hotelName,
                               String facilities, String tripDate, String tourType,
                               String pickupPoint, String companyName) {
        int compId = getCompanyIdByName(companyName);
        PackageNode node = new PackageNode(nextPackageId++, destination, days, basePrice,
                hotelName, facilities, tripDate, tourType, pickupPoint, companyName, compId);
        if (packagesHead == null) {
            packagesHead = node;
        } else {
            PackageNode curr = packagesHead;
            while (curr.next != null) curr = curr.next;
            curr.next = node;
        }
    }

    private PackageNode findPackageById(int id) {
        PackageNode curr = packagesHead;
        while (curr != null) {
            if (curr.id == id) return curr;
            curr = curr.next;
        }
        return null;
    }

    private boolean updatePackageDetails(int pkgId, int companyId, double newPrice, String newHotel, String newFacilities) {
        PackageNode curr = packagesHead;
        while (curr != null) {
            if (curr.id == pkgId && curr.companyId == companyId) {
                curr.basePrice = newPrice;
                curr.hotelName = newHotel;
                curr.facilities = newFacilities;
                return true;
            }
            curr = curr.next;
        }
        return false;
    }

    private boolean deletePackageById(int pkgId, int companyId) {
        if (packagesHead == null) return false;
        if (packagesHead.id == pkgId && packagesHead.companyId == companyId) {
            packagesHead = packagesHead.next;
            return true;
        }
        PackageNode curr = packagesHead;
        while (curr.next != null) {
            if (curr.next.id == pkgId && curr.next.companyId == companyId) {
                curr.next = curr.next.next;
                return true;
            }
            curr = curr.next;
        }
        return false;
    }

    private double calculateTotalPrice(double basePrice, String transportMode, int persons) {
        double extra = 0.0;
        if ("Train".equalsIgnoreCase(transportMode)) extra = 2500.0;
        else if ("Jeep".equalsIgnoreCase(transportMode)) extra = 7000.0;
        return (basePrice + extra) * persons;
    }

    private void insertBooking(String touristName, String destination, String date,
                               String companyName, String transportMode, int persons, double totalPrice) {
        BookingNode node = new BookingNode(nextBookingId++, touristName, destination,
                date, companyName, transportMode, persons, totalPrice);
        if (bookingsHead == null) {
            bookingsHead = node;
        } else {
            BookingNode curr = bookingsHead;
            while (curr.next != null) curr = curr.next;
            curr.next = node;
        }
    }

    private void enqueueRequest(String touristName, String companyName, String destination,
                                String travelDate, String tourType, String pickupPoint) {
        RequestNode node = new RequestNode(nextRequestId++, touristName, companyName,
                destination, travelDate, tourType, pickupPoint);
        if (queueRear == null) {
            queueFront = queueRear = node;
        } else {
            queueRear.next = node;
            queueRear = node;
        }
    }

    private RequestNode peekRequest() {
        return queueFront;
    }

    private RequestNode dequeueRequest() {
        if (queueFront == null) return null;
        RequestNode temp = queueFront;
        queueFront = queueFront.next;
        if (queueFront == null) queueRear = null;
        return temp;
    }

    private int removeExpiredRequests() {
        int removed = 0;
        while (queueFront != null && queueFront.travelDate.compareTo(CURRENT_DATE) < 0) {
            dequeueRequest();
            removed++;
        }
        RequestNode curr = queueFront;
        while (curr != null && curr.next != null) {
            if (curr.next.travelDate.compareTo(CURRENT_DATE) < 0) {
                if (curr.next == queueRear) queueRear = curr;
                curr.next = curr.next.next;
                removed++;
            } else {
                curr = curr.next;
            }
        }
        return removed;
    }

    private void pushReview(String touristName, String companyName, int stars, String feedback) {
        ReviewNode node = new ReviewNode(touristName, companyName, stars, feedback);
        node.next = stackTop;
        stackTop = node;
    }

    private double computeAverageRating(String companyName) {
        double sum = 0.0;
        int count = 0;
        ReviewNode curr = stackTop;
        while (curr != null) {
            if (curr.companyName.equalsIgnoreCase(companyName)) {
                sum += curr.stars;
                count++;
            }
            curr = curr.next;
        }
        return count == 0 ? 0.0 : (sum / count);
    }

    private int countCompanyReviews(String companyName) {
        int count = 0;
        ReviewNode curr = stackTop;
        while (curr != null) {
            if (curr.companyName.equalsIgnoreCase(companyName)) count++;
            curr = curr.next;
        }
        return count;
    }

    private int countTotalReviews() {
        int count = 0;
        ReviewNode curr = stackTop;
        while (curr != null) {
            count++;
            curr = curr.next;
        }
        return count;
    }

    private int countTouristBookings(String touristName) {
        int c = 0;
        BookingNode curr = bookingsHead;
        while (curr != null) {
            if (curr.touristName.equalsIgnoreCase(touristName)) c++;
            curr = curr.next;
        }
        return c;
    }

    private int countTouristRequests(String touristName) {
        int c = 0;
        RequestNode curr = queueFront;
        while (curr != null) {
            if (curr.touristName.equalsIgnoreCase(touristName)) c++;
            curr = curr.next;
        }
        return c;
    }

    private int countTouristReviews(String touristName) {
        int c = 0;
        ReviewNode curr = stackTop;
        while (curr != null) {
            if (curr.touristName.equalsIgnoreCase(touristName)) c++;
            curr = curr.next;
        }
        return c;
    }

    private CompanyRankItem[] getRankedApprovedCompanies(String filter) {
        int count = 0;
        AccountNode curr = accountsHead;
        while (curr != null) {
            if (curr.role.equals("Company") && curr.approved
                    && (filter.isEmpty() || curr.username.toLowerCase().contains(filter.toLowerCase()))) {
                count++;
            }
            curr = curr.next;
        }

        CompanyRankItem[] arr = new CompanyRankItem[count];
        int idx = 0;
        curr = accountsHead;
        while (curr != null) {
            if (curr.role.equals("Company") && curr.approved
                    && (filter.isEmpty() || curr.username.toLowerCase().contains(filter.toLowerCase()))) {
                arr[idx++] = new CompanyRankItem(curr, computeAverageRating(curr.username), countCompanyReviews(curr.username));
            }
            curr = curr.next;
        }

        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (arr[j].avgRating < arr[j + 1].avgRating) {
                    CompanyRankItem temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;
                }
            }
        }
        return arr;
    }

    // =========================================================================
    // TOP NAVBAR (NO OVERLAPPING EVEN WHEN WINDOW IS RESIZED / MINIMIZED)
    // =========================================================================
    private JPanel createNavbar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(WHITE);
        bar.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_SOFT),
                new EmptyBorder(10, 28, 10, 28)
        ));

        JLabel logo = new JLabel("Voyara");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(NAVY_HERO);
        logo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logo.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                showHomePage();
            }
        });
        bar.add(logo, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);

        right.add(createNavLink("Home", e -> showHomePage()));
        right.add(createNavLink("Packages", e -> {
            if (currentUser != null && currentUser.role.equals("Tourist")) showTouristExploreFullScreen("");
            else showLoginScreen("Tourist");
        }));
        right.add(createNavLink("My Bookings", e -> {
            if (currentUser != null && currentUser.role.equals("Tourist")) showTouristDashboard();
            else showLoginScreen("Tourist");
        }));

        navLoginBtn = createStyledButton("Login", GOLD_ACCENT, NAVY_HERO, 145, 34);
        navLoginBtn.addActionListener(e -> {
            if (currentUser != null) {
                currentUser = null;
                navLoginBtn.setText("Login");
                showHomePage();
            } else {
                showLoginScreen("Tourist");
            }
        });
        right.add(navLoginBtn);

        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JButton createNavLink(String label, ActionListener listener) {
        JButton b = new JButton(label);
        b.setFont(FONT_BOLD);
        b.setForeground(TEXT_DARK);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(listener);
        return b;
    }

    // =========================================================================
    // 1. HOME PAGE
    // =========================================================================
    private void showHomePage() {
        contentArea.removeAll();

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_LIGHT);

        JPanel hero = new JPanel();
        hero.setBackground(NAVY_HERO);
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBorder(new EmptyBorder(64, 40, 64, 40));

        JLabel title = new JLabel("Explore Pakistan with Voyara");
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to your portal to manage packages, book tours, track requests, and review companies");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(205, 220, 230));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton primaryLoginBtn = createStyledButton("Proceed to Login", GOLD_ACCENT, NAVY_HERO, 190, 42);
        primaryLoginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        primaryLoginBtn.addActionListener(e -> showLoginScreen("Tourist"));

        hero.add(title);
        hero.add(Box.createRigidArea(new Dimension(0, 10)));
        hero.add(subtitle);
        hero.add(Box.createRigidArea(new Dimension(0, 26)));
        hero.add(primaryLoginBtn);

        JPanel portalsWrap = new JPanel(new GridLayout(1, 3, 24, 0));
        portalsWrap.setBackground(BG_LIGHT);
        portalsWrap.setBorder(new EmptyBorder(36, 48, 42, 48));

        portalsWrap.add(createPortalOverviewCard(
                "Tourist Portal",
                "Log in with your ID, explore approved companies & available trips, book packages, and send custom tour requests.",
                TEAL_DARK,
                e -> {
                    if (currentUser != null && currentUser.role.equals("Tourist")) showTouristDashboard();
                    else showLoginScreen("Tourist");
                }
        ));

        portalsWrap.add(createPortalOverviewCard(
                "Travel Company Portal",
                "Publish new trips, manage hotels & facilities, update prices, and process tourist custom requests.",
                TEAL_LIGHT,
                e -> {
                    if (currentUser != null && currentUser.role.equals("Company")) showCompanyDashboard();
                    else showLoginScreen("Company");
                }
        ));

        portalsWrap.add(createPortalOverviewCard(
                "Admin Portal",
                "View registered companies, total reviews, inspect company ratings & feedback, and manage tourist accounts.",
                GREEN_MUTED,
                e -> {
                    if (currentUser != null && currentUser.role.equals("Admin")) showAdminDashboard();
                    else showLoginScreen("Admin");
                }
        ));

        root.add(hero, BorderLayout.NORTH);
        root.add(portalsWrap, BorderLayout.CENTER);

        contentArea.add(root, BorderLayout.CENTER);
        refreshUI();
    }

    private JPanel createPortalOverviewCard(String heading, String desc, Color accent, ActionListener onOpen) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(WHITE);
        card.setBorder(new CompoundBorder(
                new MatteBorder(4, 0, 0, 0, accent),
                new CompoundBorder(new LineBorder(BORDER_SOFT, 1), new EmptyBorder(20, 20, 20, 20))
        ));

        JLabel h = new JLabel(heading);
        h.setFont(new Font("Segoe UI", Font.BOLD, 18));
        h.setForeground(NAVY_HERO);

        JTextArea d = new JTextArea(desc);
        d.setEditable(false);
        d.setLineWrap(true);
        d.setWrapStyleWord(true);
        d.setBackground(WHITE);
        d.setForeground(TEXT_MUTED);
        d.setFont(FONT_BODY);

        JButton btn = createStyledButton("Open " + heading.split(" ")[0], accent, WHITE, 160, 38);
        btn.addActionListener(onOpen);

        card.add(h, BorderLayout.NORTH);
        card.add(d, BorderLayout.CENTER);
        card.add(btn, BorderLayout.SOUTH);
        return card;
    }

    // =========================================================================
    // 2. LOGIN & SIGN-UP (LICENSE FIELD ONLY FOR TRAVEL COMPANY)
    // =========================================================================
    private void showLoginScreen(String preselectedRole) {
        contentArea.removeAll();
        final String[] selectedRole = {preselectedRole.equals("Travel Company") ? "Company" : preselectedRole};

        JPanel bg = new JPanel(new GridBagLayout());
        bg.setBackground(BG_LIGHT);

        JPanel authCard = new JPanel(new BorderLayout(0, 16));
        authCard.setBackground(WHITE);
        authCard.setPreferredSize(new Dimension(540, 440));
        authCard.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SOFT, 1, true),
                new EmptyBorder(26, 32, 26, 32)
        ));

        JPanel topBox = new JPanel();
        topBox.setLayout(new BoxLayout(topBox, BoxLayout.Y_AXIS));
        topBox.setOpaque(false);

        JLabel heading = new JLabel("Voyara Account Portal");
        heading.setFont(FONT_TITLE);
        heading.setForeground(NAVY_HERO);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Choose a role to log in or sign up");
        sub.setFont(FONT_SUBTITLE);
        sub.setForeground(TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel roleTabs = new JPanel(new GridLayout(1, 3, 10, 0));
        roleTabs.setOpaque(false);
        roleTabs.setAlignmentX(Component.LEFT_ALIGNMENT);
        roleTabs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JButton tabTourist = createStyledButton("Tourist", GOLD_ACCENT, NAVY_HERO, 140, 36);
        JButton tabCompany = createStyledButton("Travel Company", BG_LIGHT, NAVY_HERO, 140, 36);
        JButton tabAdmin   = createStyledButton("Admin", BG_LIGHT, NAVY_HERO, 140, 36);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        JLabel userLbl = new JLabel("Username:");
        userLbl.setFont(FONT_BOLD);
        userLbl.setForeground(TEXT_DARK);
        JTextField userField = new JTextField();
        userField.setFont(FONT_BODY);
        userField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        JLabel passLbl = new JLabel("Password:");
        passLbl.setFont(FONT_BOLD);
        passLbl.setForeground(TEXT_DARK);
        JPasswordField passField = new JPasswordField();
        passField.setFont(FONT_BODY);
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        JPanel licenseRow = new JPanel();
        licenseRow.setLayout(new BoxLayout(licenseRow, BoxLayout.Y_AXIS));
        licenseRow.setOpaque(false);
        JLabel licLbl = new JLabel("Company License Number (Required for Travel Company):");
        licLbl.setFont(FONT_BOLD);
        licLbl.setForeground(TEXT_DARK);
        JTextField licField = new JTextField();
        licField.setFont(FONT_BODY);
        licField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        licenseRow.add(Box.createRigidArea(new Dimension(0, 8)));
        licenseRow.add(licLbl);
        licenseRow.add(Box.createRigidArea(new Dimension(0, 4)));
        licenseRow.add(licField);

        form.add(userLbl);
        form.add(Box.createRigidArea(new Dimension(0, 4)));
        form.add(userField);
        form.add(Box.createRigidArea(new Dimension(0, 10)));
        form.add(passLbl);
        form.add(Box.createRigidArea(new Dimension(0, 4)));
        form.add(passField);
        form.add(licenseRow);

        Runnable applyRoleState = () -> {
            boolean isTourist = selectedRole[0].equals("Tourist");
            boolean isCompany = selectedRole[0].equals("Company");
            boolean isAdmin   = selectedRole[0].equals("Admin");

            tabTourist.setBackground(isTourist ? GOLD_ACCENT : BG_LIGHT);
            tabCompany.setBackground(isCompany ? GOLD_ACCENT : BG_LIGHT);
            tabAdmin.setBackground(isAdmin ? GOLD_ACCENT : BG_LIGHT);

            // Show License Number ONLY when Travel Company is selected
            licenseRow.setVisible(isCompany);
            form.revalidate();
            form.repaint();
        };
        applyRoleState.run();

        tabTourist.addActionListener(e -> { selectedRole[0] = "Tourist"; applyRoleState.run(); });
        tabCompany.addActionListener(e -> { selectedRole[0] = "Company"; applyRoleState.run(); });
        tabAdmin.addActionListener(e -> { selectedRole[0] = "Admin"; applyRoleState.run(); });

        roleTabs.add(tabTourist);
        roleTabs.add(tabCompany);
        roleTabs.add(tabAdmin);

        topBox.add(heading);
        topBox.add(Box.createRigidArea(new Dimension(0, 4)));
        topBox.add(sub);
        topBox.add(Box.createRigidArea(new Dimension(0, 14)));
        topBox.add(roleTabs);

        JPanel bottomBox = new JPanel(new BorderLayout(0, 8));
        bottomBox.setOpaque(false);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 12, 0));
        btnRow.setOpaque(false);
        JButton loginBtn  = createStyledButton("Login", NAVY_HERO, WHITE, 180, 38);
        JButton signupBtn = createStyledButton("Sign Up", TEAL_DARK, WHITE, 180, 38);
        btnRow.add(loginBtn);
        btnRow.add(signupBtn);

        JLabel sampleHint = new JLabel("Demo: Tourist (minahil / 1234) | Company (Northern Trails / 1234) | Admin (admin / admin123)");
        sampleHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        sampleHint.setForeground(TEXT_MUTED);

        loginBtn.addActionListener(e -> {
            String u = userField.getText().trim();
            String p = new String(passField.getPassword()).trim();
            if (u.isEmpty() || p.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter username and password.");
                return;
            }
            AccountNode acc = authenticate(u, p, selectedRole[0]);
            if (acc == null) {
                JOptionPane.showMessageDialog(this, "Invalid credentials for role: " + selectedRole[0]);
                return;
            }
            if (acc.role.equals("Company") && !acc.approved) {
                JOptionPane.showMessageDialog(this, "Company account is pending Admin approval.");
                return;
            }
            currentUser = acc;
            navLoginBtn.setText("Logout (" + acc.username + ")");
            if (acc.role.equals("Admin")) showAdminDashboard();
            else if (acc.role.equals("Company")) showCompanyDashboard();
            else showTouristDashboard();
        });

        signupBtn.addActionListener(e -> {
            if (selectedRole[0].equals("Admin")) {
                JOptionPane.showMessageDialog(this, "Admin accounts cannot be created via Sign Up.");
                return;
            }
            String u = userField.getText().trim();
            String p = new String(passField.getPassword()).trim();
            String lic = selectedRole[0].equals("Company") ? licField.getText().trim() : "";
            if (u.isEmpty() || p.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter username and password.");
                return;
            }
            if (selectedRole[0].equals("Company") && lic.isEmpty()) {
                JOptionPane.showMessageDialog(this, "License number is required for Travel Company sign up.");
                return;
            }
            boolean approved = !selectedRole[0].equals("Company");
            insertAccount(u, p, selectedRole[0], lic, approved);
            JOptionPane.showMessageDialog(this, approved
                    ? "Tourist account registered! You can log in now."
                    : "Company registered as pending approval. Admin approval is required before login.");
        });

        bottomBox.add(btnRow, BorderLayout.NORTH);
        bottomBox.add(sampleHint, BorderLayout.SOUTH);

        authCard.add(topBox, BorderLayout.NORTH);
        authCard.add(form, BorderLayout.CENTER);
        authCard.add(bottomBox, BorderLayout.SOUTH);

        bg.add(authCard);
        contentArea.add(bg, BorderLayout.CENTER);
        refreshUI();
    }

    // =========================================================================
    // 3. TOURIST PORTAL
    // =========================================================================
    private void showTouristDashboard() {
        contentArea.removeAll();
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BG_LIGHT);
        root.setBorder(new EmptyBorder(18, 28, 22, 28));

        // Top Banner + Action Buttons
        JPanel topPanel = new JPanel(new BorderLayout(12, 10));
        topPanel.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel title = new JLabel("Tourist Portal");
        title.setFont(FONT_TITLE);
        title.setForeground(NAVY_HERO);

        JLabel sub = new JLabel("Signed in as " + currentUser.username + "  •  Tourist ID #" + currentUser.id);
        sub.setFont(FONT_SUBTITLE);
        sub.setForeground(TEXT_MUTED);

        titleBox.add(title);
        titleBox.add(sub);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        JButton exploreBtn = createStyledButton("Companies & Available Trips", TEAL_DARK, WHITE, 200, 36);
        JButton reqBtn     = createStyledButton("Send Custom Request", NAVY_HERO, WHITE, 175, 36);
        JButton rateBtn    = createStyledButton("Rate Company", GOLD_ACCENT, NAVY_HERO, 140, 36);
        JButton searchBtn  = createStyledButton("Search Bookings", TEAL_LIGHT, WHITE, 145, 36);

        exploreBtn.addActionListener(e -> showTouristExploreFullScreen(""));
        reqBtn.addActionListener(e -> showTouristCustomRequestFullScreen());
        rateBtn.addActionListener(e -> showTouristRateCompanyFullScreen());
        searchBtn.addActionListener(e -> {
            String q = JOptionPane.showInputDialog(this, "Enter destination to filter your bookings (leave blank for all):");
            if (q != null) showTouristBookingsFullScreen(q.trim());
        });

        actions.add(exploreBtn);
        actions.add(reqBtn);
        actions.add(rateBtn);
        actions.add(searchBtn);

        topPanel.add(titleBox, BorderLayout.WEST);
        topPanel.add(actions, BorderLayout.EAST);

        // Two-Column Clean Cards: Left = Approved Companies & Trips, Right = My Bookings
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(560);
        split.setBorder(null);

        JPanel companiesCard = new JPanel(new BorderLayout(0, 10));
        companiesCard.setBackground(WHITE);
        companiesCard.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT, 1), new EmptyBorder(16, 18, 16, 18)));

        JLabel compTitle = new JLabel("Approved Companies & Available Trips");
        compTitle.setFont(FONT_SECTION);
        compTitle.setForeground(NAVY_HERO);
        companiesCard.add(compTitle, BorderLayout.NORTH);

        JPanel compList = new JPanel();
        compList.setLayout(new BoxLayout(compList, BoxLayout.Y_AXIS));
        compList.setBackground(WHITE);

        CompanyRankItem[] ranked = getRankedApprovedCompanies("");
        for (int i = 0; i < ranked.length; i++) {
            CompanyRankItem item = ranked[i];
            JPanel row = new JPanel(new BorderLayout(8, 4));
            row.setBackground(BG_LIGHT);
            row.setBorder(new EmptyBorder(10, 12, 10, 12));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

            JLabel cName = new JLabel(item.company.username);
            cName.setFont(FONT_BOLD);
            cName.setForeground(NAVY_HERO);

            JLabel cMeta = new JLabel("Average Rating: " + String.format("%.2f", item.avgRating) + " / 5.0  (" + item.reviewCount + " reviews)");
            cMeta.setFont(FONT_SUBTITLE);
            cMeta.setForeground(TEXT_MUTED);

            JPanel textCol = new JPanel();
            textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
            textCol.setOpaque(false);
            textCol.add(cName);
            textCol.add(cMeta);

            JButton viewTripsBtn = createStyledButton("View Trips", TEAL_DARK, WHITE, 110, 32);
            final String targetComp = item.company.username;
            viewTripsBtn.addActionListener(e -> showTouristExploreFullScreen(targetComp));

            row.add(textCol, BorderLayout.CENTER);
            row.add(viewTripsBtn, BorderLayout.EAST);

            compList.add(row);
            compList.add(Box.createRigidArea(new Dimension(0, 8)));
        }
        companiesCard.add(new JScrollPane(compList), BorderLayout.CENTER);

        JPanel bookingsCard = new JPanel(new BorderLayout(0, 10));
        bookingsCard.setBackground(WHITE);
        bookingsCard.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT, 1), new EmptyBorder(16, 18, 16, 18)));

        JLabel bookTitle = new JLabel("My Bookings");
        bookTitle.setFont(FONT_SECTION);
        bookTitle.setForeground(NAVY_HERO);
        bookingsCard.add(bookTitle, BorderLayout.NORTH);

        JPanel bookList = new JPanel();
        bookList.setLayout(new BoxLayout(bookList, BoxLayout.Y_AXIS));
        bookList.setBackground(WHITE);

        BookingNode b = bookingsHead;
        boolean anyBooking = false;
        while (b != null) {
            if (b.touristName.equalsIgnoreCase(currentUser.username)) {
                anyBooking = true;
                JPanel bRow = new JPanel();
                bRow.setLayout(new BoxLayout(bRow, BoxLayout.Y_AXIS));
                bRow.setBackground(BG_LIGHT);
                bRow.setBorder(new EmptyBorder(10, 12, 10, 12));
                bRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

                JLabel bHead = new JLabel("Booking #" + b.id + "  •  " + b.destination + "  (" + b.date + ")");
                bHead.setFont(FONT_BOLD);
                bHead.setForeground(NAVY_HERO);

                JLabel bSub = new JLabel("Company: " + b.companyName + "  |  Transport: " + b.transportMode
                        + "  |  Persons: " + b.persons + "  |  Total: Rs. " + (int) b.totalPrice);
                bSub.setFont(FONT_SUBTITLE);
                bSub.setForeground(TEXT_MUTED);

                bRow.add(bHead);
                bRow.add(Box.createRigidArea(new Dimension(0, 3)));
                bRow.add(bSub);

                bookList.add(bRow);
                bookList.add(Box.createRigidArea(new Dimension(0, 8)));
            }
            b = b.next;
        }
        if (!anyBooking) {
            JLabel emptyLbl = new JLabel("No bookings yet. Explore available trips to book your tour.");
            emptyLbl.setFont(FONT_BODY);
            emptyLbl.setForeground(TEXT_MUTED);
            bookList.add(emptyLbl);
        }
        bookingsCard.add(new JScrollPane(bookList), BorderLayout.CENTER);

        split.setLeftComponent(companiesCard);
        split.setRightComponent(bookingsCard);

        root.add(topPanel, BorderLayout.NORTH);
        root.add(split, BorderLayout.CENTER);
        contentArea.add(root, BorderLayout.CENTER);
        refreshUI();
    }

    private void showTouristExploreFullScreen(String initialFilter) {
        contentArea.removeAll();
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BG_LIGHT);
        root.setBorder(new EmptyBorder(18, 28, 22, 28));

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);

        JLabel title = new JLabel("Companies & Available Trips");
        title.setFont(FONT_TITLE);
        title.setForeground(NAVY_HERO);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterBar.setOpaque(false);

        JTextField searchField = new JTextField(initialFilter, 18);
        searchField.setFont(FONT_BODY);
        JButton searchBtn = createStyledButton("Filter", TEAL_DARK, WHITE, 95, 34);
        JButton backBtn   = createStyledButton("Back to Portal", NAVY_HERO, WHITE, 130, 34);

        filterBar.add(new JLabel("Search:"));
        filterBar.add(searchField);
        filterBar.add(searchBtn);
        filterBar.add(backBtn);

        top.add(title, BorderLayout.WEST);
        top.add(filterBar, BorderLayout.EAST);

        JPanel cardsContainer = new JPanel();
        cardsContainer.setLayout(new BoxLayout(cardsContainer, BoxLayout.Y_AXIS));
        cardsContainer.setBackground(BG_LIGHT);

        Runnable renderTrips = () -> {
            cardsContainer.removeAll();
            String f = searchField.getText().trim().toLowerCase();
            PackageNode p = packagesHead;
            while (p != null) {
                if (isApprovedCompany(p.companyName)
                        && (f.isEmpty() || p.destination.toLowerCase().contains(f) || p.companyName.toLowerCase().contains(f))) {
                    final PackageNode targetPkg = p;
                    JPanel card = new JPanel(new BorderLayout(14, 6));
                    card.setBackground(WHITE);
                    card.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT, 1), new EmptyBorder(14, 18, 14, 18)));
                    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));

                    JLabel pTitle = new JLabel(targetPkg.destination + "  (" + targetPkg.days + " Days)  —  " + targetPkg.companyName);
                    pTitle.setFont(FONT_SECTION);
                    pTitle.setForeground(NAVY_HERO);

                    JLabel pInfo = new JLabel("Base Price: Rs. " + (int) targetPkg.basePrice
                            + "  |  Date: " + targetPkg.tripDate
                            + "  |  Hotel: " + targetPkg.hotelName
                            + "  |  Pickup: " + targetPkg.pickupPoint);
                    pInfo.setFont(FONT_BODY);
                    pInfo.setForeground(TEXT_MUTED);

                    JLabel pFac = new JLabel("Facilities: " + targetPkg.facilities
                            + "  •  Company Rating: " + String.format("%.2f", computeAverageRating(targetPkg.companyName)) + " / 5.0");
                    pFac.setFont(FONT_SUBTITLE);
                    pFac.setForeground(TEAL_DARK);

                    JPanel leftCol = new JPanel();
                    leftCol.setLayout(new BoxLayout(leftCol, BoxLayout.Y_AXIS));
                    leftCol.setOpaque(false);
                    leftCol.add(pTitle);
                    leftCol.add(Box.createRigidArea(new Dimension(0, 4)));
                    leftCol.add(pInfo);
                    leftCol.add(Box.createRigidArea(new Dimension(0, 3)));
                    leftCol.add(pFac);

                    JButton bookBtn = createStyledButton("Book Package", GOLD_ACCENT, NAVY_HERO, 140, 38);
                    bookBtn.addActionListener(e -> bookPackageAction(targetPkg));

                    card.add(leftCol, BorderLayout.CENTER);
                    card.add(bookBtn, BorderLayout.EAST);

                    cardsContainer.add(card);
                    cardsContainer.add(Box.createRigidArea(new Dimension(0, 10)));
                }
                p = p.next;
            }
            cardsContainer.revalidate();
            cardsContainer.repaint();
        };

        searchBtn.addActionListener(e -> renderTrips.run());
        backBtn.addActionListener(e -> showTouristDashboard());
        renderTrips.run();

        root.add(top, BorderLayout.NORTH);
        root.add(new JScrollPane(cardsContainer), BorderLayout.CENTER);
        contentArea.add(root, BorderLayout.CENTER);
        refreshUI();
    }

    private void bookPackageAction(PackageNode target) {
        String paxStr = JOptionPane.showInputDialog(this, "Enter number of persons:", "1");
        if (paxStr == null) return;
        int persons;
        try {
            persons = Math.max(1, Integer.parseInt(paxStr.trim()));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number of persons.");
            return;
        }

        String[] modes = {"Standard (Rs. 0)", "Train (+Rs. 2,500)", "Jeep (+Rs. 7,000)"};
        int ch = JOptionPane.showOptionDialog(this,
                "Destination: " + target.destination + "\nBase Price: Rs. " + (int) target.basePrice + " x " + persons + "\nSelect Transport:",
                "Confirm Booking",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, modes, modes[0]);

        String mode = (ch == 1) ? "Train" : (ch == 2) ? "Jeep" : "Standard";
        double total = calculateTotalPrice(target.basePrice, mode, persons);
        insertBooking(currentUser.username, target.destination, target.tripDate,
                target.companyName, mode, persons, total);

        JOptionPane.showMessageDialog(this,
                "Booking confirmed!\nDestination: " + target.destination
                        + "\nCompany: " + target.companyName
                        + "\nTotal Price: Rs. " + (int) total);
        showTouristDashboard();
    }

    private void showTouristCustomRequestFullScreen() {
        contentArea.removeAll();
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BG_LIGHT);
        root.setBorder(new EmptyBorder(18, 28, 22, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Send Custom Tour Request");
        title.setFont(FONT_TITLE);
        title.setForeground(NAVY_HERO);
        JButton backBtn = createStyledButton("Back to Portal", NAVY_HERO, WHITE, 130, 34);
        backBtn.addActionListener(e -> showTouristDashboard());
        top.add(title, BorderLayout.WEST);
        top.add(backBtn, BorderLayout.EAST);

        JPanel card = new JPanel(new GridLayout(6, 2, 12, 12));
        card.setBackground(WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT, 1), new EmptyBorder(24, 28, 24, 28)));

        JTextField compF = new JTextField("Northern Trails");
        JTextField destF = new JTextField();
        JTextField dateF = new JTextField("2027-01-22");
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Within Country", "Within City"});
        JTextField pickF = new JTextField("Lahore");

        compF.setFont(FONT_BODY);
        destF.setFont(FONT_BODY);
        dateF.setFont(FONT_BODY);
        typeBox.setFont(FONT_BODY);
        pickF.setFont(FONT_BODY);

        card.add(createFieldLabel("Approved Company Name:"));
        card.add(compF);
        card.add(createFieldLabel("Requested Destination:"));
        card.add(destF);
        card.add(createFieldLabel("Travel Date (YYYY-MM-DD):"));
        card.add(dateF);
        card.add(createFieldLabel("Tour Type:"));
        card.add(typeBox);
        card.add(createFieldLabel("Pickup Point:"));
        card.add(pickF);

        JButton submitBtn = createStyledButton("Submit Request", TEAL_DARK, WHITE, 180, 38);
        submitBtn.addActionListener(e -> {
            String comp = compF.getText().trim();
            String dest = destF.getText().trim();
            if (!isApprovedCompany(comp)) {
                JOptionPane.showMessageDialog(this, "Please enter an approved company name.");
                return;
            }
            if (dest.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a destination.");
                return;
            }
            enqueueRequest(currentUser.username, comp, dest,
                    dateF.getText().trim(), (String) typeBox.getSelectedItem(), pickF.getText().trim());
            JOptionPane.showMessageDialog(this, "Custom request submitted to " + comp + ".");
            showTouristDashboard();
        });

        card.add(new JLabel(""));
        card.add(submitBtn);

        root.add(top, BorderLayout.NORTH);
        root.add(card, BorderLayout.CENTER);
        contentArea.add(root, BorderLayout.CENTER);
        refreshUI();
    }

    private void showTouristRateCompanyFullScreen() {
        contentArea.removeAll();
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BG_LIGHT);
        root.setBorder(new EmptyBorder(18, 28, 22, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Rate a Travel Company");
        title.setFont(FONT_TITLE);
        title.setForeground(NAVY_HERO);
        JButton backBtn = createStyledButton("Back to Portal", NAVY_HERO, WHITE, 130, 34);
        backBtn.addActionListener(e -> showTouristDashboard());
        top.add(title, BorderLayout.WEST);
        top.add(backBtn, BorderLayout.EAST);

        JPanel card = new JPanel(new GridLayout(4, 2, 12, 14));
        card.setBackground(WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT, 1), new EmptyBorder(24, 28, 24, 28)));

        JTextField compF = new JTextField("Northern Trails");
        JComboBox<Integer> starsBox = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        JTextField fbF = new JTextField();

        compF.setFont(FONT_BODY);
        starsBox.setFont(FONT_BODY);
        fbF.setFont(FONT_BODY);

        card.add(createFieldLabel("Company Name:"));
        card.add(compF);
        card.add(createFieldLabel("Rating (1 to 5 Stars):"));
        card.add(starsBox);
        card.add(createFieldLabel("Your Feedback:"));
        card.add(fbF);

        JButton submitBtn = createStyledButton("Submit Review", GOLD_ACCENT, NAVY_HERO, 180, 38);
        submitBtn.addActionListener(e -> {
            String comp = compF.getText().trim();
            if (comp.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a company name.");
                return;
            }
            pushReview(currentUser.username, comp, (Integer) starsBox.getSelectedItem(), fbF.getText().trim());
            JOptionPane.showMessageDialog(this,
                    "Review saved!\nUpdated average rating for " + comp + ": "
                            + String.format("%.2f", computeAverageRating(comp)));
            showTouristDashboard();
        });

        card.add(new JLabel(""));
        card.add(submitBtn);

        root.add(top, BorderLayout.NORTH);
        root.add(card, BorderLayout.CENTER);
        contentArea.add(root, BorderLayout.CENTER);
        refreshUI();
    }

    private void showTouristBookingsFullScreen(String destFilter) {
        contentArea.removeAll();
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BG_LIGHT);
        root.setBorder(new EmptyBorder(18, 28, 22, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("My Bookings" + (destFilter.isEmpty() ? "" : " — Filter: " + destFilter));
        title.setFont(FONT_TITLE);
        title.setForeground(NAVY_HERO);
        JButton backBtn = createStyledButton("Back to Portal", NAVY_HERO, WHITE, 130, 34);
        backBtn.addActionListener(e -> showTouristDashboard());
        top.add(title, BorderLayout.WEST);
        top.add(backBtn, BorderLayout.EAST);

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(BG_LIGHT);

        String f = destFilter.toLowerCase();
        BookingNode curr = bookingsHead;
        while (curr != null) {
            if (curr.touristName.equalsIgnoreCase(currentUser.username)
                    && (f.isEmpty() || curr.destination.toLowerCase().contains(f))) {
                JPanel row = new JPanel();
                row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
                row.setBackground(WHITE);
                row.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT, 1), new EmptyBorder(12, 16, 12, 16)));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

                JLabel l1 = new JLabel("Booking #" + curr.id + "  •  " + curr.destination + "  (" + curr.date + ")");
                l1.setFont(FONT_BOLD);
                l1.setForeground(NAVY_HERO);

                JLabel l2 = new JLabel("Company: " + curr.companyName + "  |  Transport: " + curr.transportMode
                        + "  |  Persons: " + curr.persons + "  |  Total: Rs. " + (int) curr.totalPrice);
                l2.setFont(FONT_BODY);
                l2.setForeground(TEXT_MUTED);

                row.add(l1);
                row.add(Box.createRigidArea(new Dimension(0, 3)));
                row.add(l2);

                list.add(row);
                list.add(Box.createRigidArea(new Dimension(0, 8)));
            }
            curr = curr.next;
        }

        root.add(top, BorderLayout.NORTH);
        root.add(new JScrollPane(list), BorderLayout.CENTER);
        contentArea.add(root, BorderLayout.CENTER);
        refreshUI();
    }

    // =========================================================================
    // 4. TRAVEL COMPANY PORTAL (FULL-SCREEN FORMS, NO OVERLAP, CLEAN LABELS)
    // =========================================================================
    private void showCompanyDashboard() {
        contentArea.removeAll();
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BG_LIGHT);
        root.setBorder(new EmptyBorder(18, 28, 22, 28));

        JPanel topHeader = new JPanel(new BorderLayout(12, 10));
        topHeader.setOpaque(false);

        JPanel infoBox = new JPanel();
        infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));
        infoBox.setOpaque(false);

        JLabel title = new JLabel("Travel Company Portal — " + currentUser.username);
        title.setFont(FONT_TITLE);
        title.setForeground(NAVY_HERO);

        JLabel sub = new JLabel("Average Rating: " + String.format("%.2f", computeAverageRating(currentUser.username))
                + " / 5.0  •  Total Reviews: " + countCompanyReviews(currentUser.username));
        sub.setFont(FONT_SUBTITLE);
        sub.setForeground(TEXT_MUTED);

        infoBox.add(title);
        infoBox.add(sub);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        JButton addTripBtn     = createStyledButton("+ Add Trip / Package", TEAL_DARK, WHITE, 165, 34);
        JButton manageHotelBtn = createStyledButton("Manage Hotels & Price", NAVY_HERO, WHITE, 175, 34);
        JButton delTripBtn     = createStyledButton("Delete Package", WARN_RED, WHITE, 130, 34);
        JButton approveReqBtn  = createStyledButton("Approve Next Request", GOLD_ACCENT, NAVY_HERO, 170, 34);
        JButton expBtn         = createStyledButton("Remove Expired", TEAL_LIGHT, WHITE, 135, 34);

        addTripBtn.addActionListener(e -> showCompanyAddTripFullScreen());
        manageHotelBtn.addActionListener(e -> showCompanyManageHotelPriceFullScreen());
        delTripBtn.addActionListener(e -> {
            String idStr = JOptionPane.showInputDialog(this, "Enter Package ID to delete:");
            if (idStr == null) return;
            try {
                if (deletePackageById(Integer.parseInt(idStr.trim()), currentUser.id)) {
                    JOptionPane.showMessageDialog(this, "Package deleted.");
                    showCompanyDashboard();
                } else {
                    JOptionPane.showMessageDialog(this, "Package ID not found.");
                }
            } catch (Exception ignored) {}
        });
        approveReqBtn.addActionListener(e -> {
            removeExpiredRequests();
            RequestNode front = dequeueRequest();
            if (front == null) {
                JOptionPane.showMessageDialog(this, "No pending custom requests available.");
                return;
            }
            double price = calculateTotalPrice(25000, "Standard", 1);
            insertBooking(front.touristName, front.destination, front.travelDate,
                    currentUser.username, "Custom (" + front.tourType + ")", 1, price);
            JOptionPane.showMessageDialog(this,
                    "Approved custom request for " + front.touristName + " (" + front.destination + ").");
            showCompanyDashboard();
        });
        expBtn.addActionListener(e -> {
            int removed = removeExpiredRequests();
            JOptionPane.showMessageDialog(this, "Removed " + removed + " expired request(s).");
            showCompanyDashboard();
        });

        actions.add(addTripBtn);
        actions.add(manageHotelBtn);
        actions.add(delTripBtn);
        actions.add(approveReqBtn);
        actions.add(expBtn);

        topHeader.add(infoBox, BorderLayout.WEST);
        topHeader.add(actions, BorderLayout.EAST);

        // Main Split: Left = Packages & Hotels, Right = Custom Requests & Bookings
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(580);
        split.setBorder(null);

        JPanel pkgPanel = new JPanel(new BorderLayout(0, 10));
        pkgPanel.setBackground(WHITE);
        pkgPanel.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT, 1), new EmptyBorder(16, 18, 16, 18)));
        JLabel pkgTitle = new JLabel("My Packages, Hotels & Facilities");
        pkgTitle.setFont(FONT_SECTION);
        pkgTitle.setForeground(NAVY_HERO);
        pkgPanel.add(pkgTitle, BorderLayout.NORTH);

        JPanel pkgList = new JPanel();
        pkgList.setLayout(new BoxLayout(pkgList, BoxLayout.Y_AXIS));
        pkgList.setBackground(WHITE);

        PackageNode p = packagesHead;
        while (p != null) {
            if (p.companyId == currentUser.id) {
                JPanel pCard = new JPanel();
                pCard.setLayout(new BoxLayout(pCard, BoxLayout.Y_AXIS));
                pCard.setBackground(BG_LIGHT);
                pCard.setBorder(new EmptyBorder(10, 12, 10, 12));
                pCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

                JLabel l1 = new JLabel("Pkg #" + p.id + "  •  " + p.destination + "  (" + p.days + " Days)  •  Rs. " + (int) p.basePrice);
                l1.setFont(FONT_BOLD);
                l1.setForeground(NAVY_HERO);

                JLabel l2 = new JLabel("Hotel: " + p.hotelName + "  |  Date: " + p.tripDate + "  |  Pickup: " + p.pickupPoint);
                l2.setFont(FONT_SUBTITLE);
                l2.setForeground(TEXT_MUTED);

                JLabel l3 = new JLabel("Facilities: " + p.facilities);
                l3.setFont(FONT_SUBTITLE);
                l3.setForeground(TEAL_DARK);

                pCard.add(l1);
                pCard.add(l2);
                pCard.add(l3);

                pkgList.add(pCard);
                pkgList.add(Box.createRigidArea(new Dimension(0, 8)));
            }
            p = p.next;
        }
        pkgPanel.add(new JScrollPane(pkgList), BorderLayout.CENTER);

        JPanel rightCol = new JPanel(new GridLayout(2, 1, 0, 12));
        rightCol.setOpaque(false);

        JPanel reqPanel = new JPanel(new BorderLayout(0, 8));
        reqPanel.setBackground(WHITE);
        reqPanel.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT, 1), new EmptyBorder(14, 16, 14, 16)));
        JLabel reqTitle = new JLabel("Custom Tour Requests");
        reqTitle.setFont(FONT_SECTION);
        reqTitle.setForeground(NAVY_HERO);
        reqPanel.add(reqTitle, BorderLayout.NORTH);

        JTextArea reqArea = new JTextArea();
        reqArea.setEditable(false);
        reqArea.setFont(FONT_BODY);
        reqArea.setForeground(TEXT_DARK);
        StringBuilder rSb = new StringBuilder();
        RequestNode r = queueFront;
        while (r != null) {
            rSb.append("Request #").append(r.id)
                    .append("  |  Tourist: ").append(r.touristName)
                    .append("  |  Company: ").append(r.companyName)
                    .append("  |  Destination: ").append(r.destination)
                    .append("  |  Date: ").append(r.travelDate)
                    .append("  |  Pickup: ").append(r.pickupPoint).append("\n");
            r = r.next;
        }
        reqArea.setText(rSb.length() == 0 ? "No pending custom tour requests." : rSb.toString());
        reqPanel.add(new JScrollPane(reqArea), BorderLayout.CENTER);

        JPanel bookPanel = new JPanel(new BorderLayout(0, 8));
        bookPanel.setBackground(WHITE);
        bookPanel.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT, 1), new EmptyBorder(14, 16, 14, 16)));
        JLabel bookTitle = new JLabel("Confirmed Bookings");
        bookTitle.setFont(FONT_SECTION);
        bookTitle.setForeground(NAVY_HERO);
        bookPanel.add(bookTitle, BorderLayout.NORTH);

        JTextArea bookArea = new JTextArea();
        bookArea.setEditable(false);
        bookArea.setFont(FONT_BODY);
        bookArea.setForeground(TEXT_DARK);
        StringBuilder bSb = new StringBuilder();
        BookingNode b = bookingsHead;
        while (b != null) {
            if (b.companyName.equalsIgnoreCase(currentUser.username)) {
                bSb.append("Booking #").append(b.id)
                        .append("  |  Tourist: ").append(b.touristName)
                        .append("  |  Destination: ").append(b.destination)
                        .append("  |  Date: ").append(b.date)
                        .append("  |  Persons: ").append(b.persons)
                        .append("  |  Total: Rs. ").append((int) b.totalPrice).append("\n");
            }
            b = b.next;
        }
        bookArea.setText(bSb.length() == 0 ? "No confirmed bookings yet." : bSb.toString());
        bookPanel.add(new JScrollPane(bookArea), BorderLayout.CENTER);

        rightCol.add(reqPanel);
        rightCol.add(bookPanel);

        split.setLeftComponent(pkgPanel);
        split.setRightComponent(rightCol);

        root.add(topHeader, BorderLayout.NORTH);
        root.add(split, BorderLayout.CENTER);
        contentArea.add(root, BorderLayout.CENTER);
        refreshUI();
    }

    private void showCompanyAddTripFullScreen() {
        contentArea.removeAll();
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BG_LIGHT);
        root.setBorder(new EmptyBorder(18, 28, 22, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Add New Trip & Package");
        title.setFont(FONT_TITLE);
        title.setForeground(NAVY_HERO);
        JButton backBtn = createStyledButton("Back to Portal", NAVY_HERO, WHITE, 130, 34);
        backBtn.addActionListener(e -> showCompanyDashboard());
        top.add(title, BorderLayout.WEST);
        top.add(backBtn, BorderLayout.EAST);

        JPanel formCard = new JPanel(new GridLayout(9, 2, 12, 10));
        formCard.setBackground(WHITE);
        formCard.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT, 1), new EmptyBorder(20, 26, 20, 26)));

        JTextField destF  = new JTextField("Fairy Meadows");
        JTextField daysF  = new JTextField("5");
        JTextField priceF = new JTextField("35000");
        JTextField hotelF = new JTextField("Raikot & Fairy Meadows Camp/Hotel");
        JTextField facF   = new JTextField("Breakfast, Dinner, Bonfire, Guide");
        JTextField dateF  = new JTextField("2027-01-20");
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Within Country", "Within City"});
        JTextField pickF  = new JTextField("Lahore");

        Font[] fList = {FONT_BODY};
        destF.setFont(fList[0]); daysF.setFont(fList[0]); priceF.setFont(fList[0]);
        hotelF.setFont(fList[0]); facF.setFont(fList[0]); dateF.setFont(fList[0]);
        typeBox.setFont(fList[0]); pickF.setFont(fList[0]);

        formCard.add(createFieldLabel("Destination:")); formCard.add(destF);
        formCard.add(createFieldLabel("Duration (Days):")); formCard.add(daysF);
        formCard.add(createFieldLabel("Base Price (Rs.):")); formCard.add(priceF);
        formCard.add(createFieldLabel("Hotel Name:")); formCard.add(hotelF);
        formCard.add(createFieldLabel("Facilities:")); formCard.add(facF);
        formCard.add(createFieldLabel("Trip Date (YYYY-MM-DD):")); formCard.add(dateF);
        formCard.add(createFieldLabel("Tour Type:")); formCard.add(typeBox);
        formCard.add(createFieldLabel("Pickup Point:")); formCard.add(pickF);

        JButton saveBtn = createStyledButton("Save Trip", TEAL_DARK, WHITE, 160, 38);
        saveBtn.addActionListener(e -> {
            try {
                insertPackage(destF.getText().trim(), Integer.parseInt(daysF.getText().trim()),
                        Double.parseDouble(priceF.getText().trim()), hotelF.getText().trim(),
                        facF.getText().trim(), dateF.getText().trim(),
                        (String) typeBox.getSelectedItem(), pickF.getText().trim(), currentUser.username);
                JOptionPane.showMessageDialog(this, "New trip added.");
                showCompanyDashboard();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numbers for days and price.");
            }
        });

        formCard.add(new JLabel(""));
        formCard.add(saveBtn);

        root.add(top, BorderLayout.NORTH);
        root.add(formCard, BorderLayout.CENTER);
        contentArea.add(root, BorderLayout.CENTER);
        refreshUI();
    }

    private void showCompanyManageHotelPriceFullScreen() {
        contentArea.removeAll();
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BG_LIGHT);
        root.setBorder(new EmptyBorder(18, 28, 22, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Manage Hotel, Facilities & Price");
        title.setFont(FONT_TITLE);
        title.setForeground(NAVY_HERO);
        JButton backBtn = createStyledButton("Back to Portal", NAVY_HERO, WHITE, 130, 34);
        backBtn.addActionListener(e -> showCompanyDashboard());
        top.add(title, BorderLayout.WEST);
        top.add(backBtn, BorderLayout.EAST);

        JPanel formCard = new JPanel(new GridLayout(5, 2, 12, 12));
        formCard.setBackground(WHITE);
        formCard.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT, 1), new EmptyBorder(24, 28, 24, 28)));

        JTextField idF    = new JTextField();
        JTextField priceF = new JTextField();
        JTextField hotelF = new JTextField();
        JTextField facF   = new JTextField();

        idF.setFont(FONT_BODY); priceF.setFont(FONT_BODY);
        hotelF.setFont(FONT_BODY); facF.setFont(FONT_BODY);

        formCard.add(createFieldLabel("Package ID:")); formCard.add(idF);
        formCard.add(createFieldLabel("Updated Base Price (Rs.):")); formCard.add(priceF);
        formCard.add(createFieldLabel("Updated Hotel Name:")); formCard.add(hotelF);
        formCard.add(createFieldLabel("Updated Facilities:")); formCard.add(facF);

        JButton updateBtn = createStyledButton("Update Package", TEAL_DARK, WHITE, 160, 38);
        updateBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idF.getText().trim());
                double pr = Double.parseDouble(priceF.getText().trim());
                if (updatePackageDetails(id, currentUser.id, pr, hotelF.getText().trim(), facF.getText().trim())) {
                    JOptionPane.showMessageDialog(this, "Hotel, facilities, and price updated.");
                    showCompanyDashboard();
                } else {
                    JOptionPane.showMessageDialog(this, "Package ID not found for your company.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid ID and price.");
            }
        });

        formCard.add(new JLabel(""));
        formCard.add(updateBtn);

        root.add(top, BorderLayout.NORTH);
        root.add(formCard, BorderLayout.CENTER);
        contentArea.add(root, BorderLayout.CENTER);
        refreshUI();
    }

    // =========================================================================
    // 5. ADMIN PORTAL (CLEAN FONT, APPROVE/DELETE BY ID, TOURIST ACTIVITIES)
    // =========================================================================
    private void showAdminDashboard() {
        contentArea.removeAll();
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(18, 28, 22, 28));

        int totalCompanies = 0;
        int totalTourists = 0;
        AccountNode a = accountsHead;
        while (a != null) {
            if ("Company".equals(a.role)) totalCompanies++;
            if ("Tourist".equals(a.role)) totalTourists++;
            a = a.next;
        }
        int totalReviews = countTotalReviews();

        JPanel topStats = new JPanel(new GridLayout(1, 3, 18, 0));
        topStats.setOpaque(false);
        topStats.add(createStatCard("Registered Companies", String.valueOf(totalCompanies), TEAL_DARK));
        topStats.add(createStatCard("Total Reviews", String.valueOf(totalReviews), GOLD_ACCENT));
        topStats.add(createStatCard("Registered Tourists", String.valueOf(totalTourists), NAVY_HERO));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(430);
        split.setBorder(null);

        JTextArea detailArea = new JTextArea();
        detailArea.setEditable(false);
        detailArea.setFont(FONT_BODY);
        detailArea.setForeground(TEXT_DARK);
        detailArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        JPanel leftCompPanel = new JPanel(new BorderLayout(0, 8));
        leftCompPanel.setBackground(WHITE);
        leftCompPanel.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT, 1), new EmptyBorder(14, 14, 14, 14)));

        JLabel compHeading = new JLabel("Registered Companies (Click to view details)");
        compHeading.setFont(FONT_SECTION);
        compHeading.setForeground(NAVY_HERO);
        leftCompPanel.add(compHeading, BorderLayout.NORTH);

        JPanel compListBox = new JPanel();
        compListBox.setLayout(new BoxLayout(compListBox, BoxLayout.Y_AXIS));
        compListBox.setBackground(WHITE);

        AccountNode currComp = accountsHead;
        while (currComp != null) {
            if ("Company".equals(currComp.role)) {
                final AccountNode targetComp = currComp;
                JButton itemBtn = new JButton(
                        "ID #" + targetComp.id + "  •  " + targetComp.username
                                + "  [" + (targetComp.approved ? "Approved" : "Not Approved") + "]"
                                + "  •  Avg " + String.format("%.1f", computeAverageRating(targetComp.username)) + " / 5"
                );
                itemBtn.setFont(FONT_BOLD);
                itemBtn.setHorizontalAlignment(SwingConstants.LEFT);
                itemBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
                itemBtn.setBackground(BG_LIGHT);
                itemBtn.setForeground(TEXT_DARK);
                itemBtn.setFocusPainted(false);
                itemBtn.addActionListener(e -> detailArea.setText(buildCompanyInspectorText(targetComp)));
                compListBox.add(itemBtn);
                compListBox.add(Box.createRigidArea(new Dimension(0, 6)));
            }
            currComp = currComp.next;
        }
        leftCompPanel.add(new JScrollPane(compListBox), BorderLayout.CENTER);

        JPanel adminActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        adminActions.setBackground(WHITE);

        JButton approveBtn     = createStyledButton("Approve Company", TEAL_DARK, WHITE, 145, 34);
        JButton delCompBtn     = createStyledButton("Delete Company", WARN_RED, WHITE, 145, 34);
        JButton touristsBtn    = createStyledButton("Tourist Activities", NAVY_HERO, WHITE, 165, 34);
        JButton flagTouristBtn = createStyledButton("Flag / Unflag Tourist", GOLD_ACCENT, NAVY_HERO, 175, 34);

        approveBtn.addActionListener(e -> {
            String idS = JOptionPane.showInputDialog(this, "Enter Company ID to approve:");
            if (idS == null) return;
            try {
                int compId = Integer.parseInt(idS.trim());
                AccountNode acc = findAccountById(compId);
                if (acc != null && "Company".equals(acc.role)) {
                    acc.approved = true;
                    JOptionPane.showMessageDialog(this, "Company #" + compId + " (" + acc.username + ") approved.");
                    showAdminDashboard();
                } else {
                    JOptionPane.showMessageDialog(this, "Company ID not found.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid Company ID.");
            }
        });

        delCompBtn.addActionListener(e -> {
            String idS = JOptionPane.showInputDialog(this, "Enter Company ID to delete (removes its packages too):");
            if (idS == null) return;
            try {
                int compId = Integer.parseInt(idS.trim());
                if (deleteCompanyAndPackages(compId)) {
                    JOptionPane.showMessageDialog(this, "Company #" + compId + " and its packages deleted.");
                    showAdminDashboard();
                } else {
                    JOptionPane.showMessageDialog(this, "Company ID not found.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid Company ID.");
            }
        });

        touristsBtn.addActionListener(e -> detailArea.setText(buildTouristActivitiesText()));

        flagTouristBtn.addActionListener(e -> {
            String idS = JOptionPane.showInputDialog(this, "Enter Tourist ID to toggle flag status:");
            if (idS == null) return;
            try {
                AccountNode t = findAccountById(Integer.parseInt(idS.trim()));
                if (t != null && "Tourist".equals(t.role)) {
                    t.flagged = !t.flagged;
                    t.flagReason = t.flagged ? "Flagged by Admin" : "Normal";
                    detailArea.setText(buildTouristActivitiesText());
                } else {
                    JOptionPane.showMessageDialog(this, "Tourist ID not found.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid Tourist ID.");
            }
        });

        adminActions.add(approveBtn);
        adminActions.add(delCompBtn);
        adminActions.add(touristsBtn);
        adminActions.add(flagTouristBtn);

        JPanel rightPanel = new JPanel(new BorderLayout(0, 8));
        rightPanel.setBackground(WHITE);
        rightPanel.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT, 1), new EmptyBorder(14, 14, 14, 14)));
        rightPanel.add(adminActions, BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(detailArea), BorderLayout.CENTER);

        detailArea.setText("Click any company on the left to inspect its profile, rating, and customer feedback,\nor click 'Tourist Activities' to view tourist bookings, custom requests, and reviews.");

        split.setLeftComponent(leftCompPanel);
        split.setRightComponent(rightPanel);

        panel.add(topStats, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);
        contentArea.add(panel, BorderLayout.CENTER);
        refreshUI();
    }

    private JPanel createStatCard(String label, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(WHITE);
        card.setBorder(new CompoundBorder(
                new MatteBorder(0, 4, 0, 0, accent),
                new CompoundBorder(new LineBorder(BORDER_SOFT, 1), new EmptyBorder(14, 18, 14, 18))
        ));

        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_SUBTITLE);
        lbl.setForeground(TEXT_MUTED);

        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 24));
        val.setForeground(NAVY_HERO);

        card.add(lbl, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        return card;
    }

    private String buildCompanyInspectorText(AccountNode comp) {
        double avg = computeAverageRating(comp.username);
        int revCount = countCompanyReviews(comp.username);
        String happiness = revCount == 0 ? "No customer reviews yet"
                : (avg >= 4.0) ? "Customers are generally happy (" + String.format("%.2f", avg) + " / 5.0)"
                : (avg >= 2.5) ? "Mixed customer feedback (" + String.format("%.2f", avg) + " / 5.0)"
                : "Low rating / needs attention (" + String.format("%.2f", avg) + " / 5.0)";

        StringBuilder sb = new StringBuilder();
        sb.append("COMPANY DETAILS & CUSTOMER FEEDBACK\n");
        sb.append("--------------------------------------------------\n");
        sb.append("Company ID      : ").append(comp.id).append("\n");
        sb.append("Company Name    : ").append(comp.username).append("\n");
        sb.append("License Number  : ").append(comp.licenseNo).append("\n");
        sb.append("Status          : ").append(comp.approved ? "Approved" : "Not Approved").append("\n");
        sb.append("Average Rating  : ").append(String.format("%.2f", avg)).append(" / 5.0  (").append(revCount).append(" reviews)\n");
        sb.append("Customer Summary: ").append(happiness).append("\n\n");

        sb.append("Packages & Hotels\n");
        sb.append("--------------------------------------------------\n");
        PackageNode p = packagesHead;
        while (p != null) {
            if (p.companyId == comp.id) {
                sb.append("• ").append(p.destination).append(" (").append(p.days).append(" days) — Rs. ").append((int) p.basePrice)
                        .append(" | Hotel: ").append(p.hotelName).append(" | Facilities: ").append(p.facilities).append("\n");
            }
            p = p.next;
        }

        sb.append("\nCustomer Reviews\n");
        sb.append("--------------------------------------------------\n");
        ReviewNode r = stackTop;
        while (r != null) {
            if (r.companyName.equalsIgnoreCase(comp.username)) {
                sb.append("• [").append(r.stars).append("/5] by ").append(r.touristName)
                        .append(": ").append(r.feedback).append("\n");
            }
            r = r.next;
        }
        return sb.toString();
    }

    private String buildTouristActivitiesText() {
        StringBuilder sb = new StringBuilder("TOURIST ACTIVITIES OVERVIEW\n");
        sb.append("--------------------------------------------------\n\n");
        AccountNode curr = accountsHead;
        while (curr != null) {
            if ("Tourist".equals(curr.role)) {
                int bCount = countTouristBookings(curr.username);
                int qCount = countTouristRequests(curr.username);
                int rCount = countTouristReviews(curr.username);
                String status = curr.flagged ? "Flagged (" + curr.flagReason + ")" : "Active";

                sb.append("ID #").append(curr.id)
                        .append("  •  Tourist: ").append(curr.username)
                        .append("  |  Bookings: ").append(bCount)
                        .append("  |  Custom Requests: ").append(qCount)
                        .append("  |  Reviews: ").append(rCount)
                        .append("  |  Status: ").append(status).append("\n");
            }
            curr = curr.next;
        }
        return sb.toString();
    }

    // =========================================================================
    // UI HELPERS
    // =========================================================================
    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(TEXT_DARK);
        return lbl;
    }

    private void refreshUI() {
        contentArea.revalidate();
        contentArea.repaint();
    }

    private JButton createStyledButton(String text, Color bg, Color fg, int width, int height) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(FONT_BTN);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(width, height));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Voyara().setVisible(true));
    }
}
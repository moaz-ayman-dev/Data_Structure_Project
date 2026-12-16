
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        InboxManager inboxManager = new InboxManager(); //& member 3
        UserManager userManager = new UserManager(); //b3ml object mn el UserManager 3shan a'dar astd3i el methods bta3ti mn hnak
        ProfanityFilter profanityFilter = new ProfanityFilter();
        MessageManager messageManager = new MessageManager(userManager, inboxManager, profanityFilter);
        FileManager fileManager = new FileManager();
        userManager.restoreUsers(fileManager.loadUsers());
        int maxMsgId = fileManager.loadMessages(userManager);
        messageManager.setNextMessageId(maxMsgId + 1);
        fileManager.loadFavorites(inboxManager, userManager.getAllUsers());

        Scanner scanner = new Scanner(System.in);
        //hna ana 3mlt 7aga zy wagha tr7ibya ll user b ka'mt e5tyarat 3shan nshof el action el user hy3mlo
        System.out.println("--Welcome to Saraha!--");
        System.out.println("1. Register a new account");
        System.out.println("2. Login to your account");
        System.out.println("3. Exit!");

        System.out.println("Enter your choice!"); //hna b5li el user y5tar w yd5l el kema mn el arkam ele fo'
        System.out.print("Your choice is: ");
        int choice = scanner.nextInt();
        scanner.nextLine(); //bn3ml dh 3shan mtbwzsh ed5al el nsos el b3d ed5al el rkm

        User loggedInUser = null;
        if (choice == 1) {
            System.out.print("Enter your username: ");
            String username = scanner.nextLine();
            System.out.print("Enter your password: ");
            String password = scanner.nextLine();

            boolean isRegistered = userManager.registerUser(username, password);//hna b3ml b'a user gdid b username w password godad
            if (isRegistered) {
                fileManager.saveUsers(userManager.getAllUsers());
                System.out.println("----------------------------------------");
                System.out.println("Now one step left ahead of us!");
                System.out.println("Login into your new account!");
                System.out.print("Enter your username: ");
                username = scanner.nextLine();
                System.out.print("Enter your password: ");
                password = scanner.nextLine();

                loggedInUser = userManager.loginUser(username, password);
            }
        } else if (choice == 2) {
            System.out.print("Enter your username: ");
            String username = scanner.nextLine();
            System.out.print("Enter your password: ");
            String password = scanner.nextLine();

            loggedInUser = userManager.loginUser(username, password);

        } else if (choice == 3) {
            System.out.println("See you later!");
        } else {
            System.out.println("Enter a valid number!");
        }
        //hna bnt'kd mn el en el user mwgod f3la wla msh mwgod 3ndi
        if (loggedInUser != null) {
            System.out.println("Login Successful! Welcome " + loggedInUser.username);
            System.out.println("Your ID is: " + loggedInUser.id);
            System.out.println("----------------------------------------");
            int userChoice = 0;
            while (userChoice != 5) {
                System.out.println("1. Add a Contact");
                System.out.println("2. View Contacts and Send a Message");
                System.out.println("3. View Received Messages");
                System.out.println("4: View Favourite Messages Menu");
                System.out.println("5: Logout!");
                System.out.println("Enter your Choice: ");
                userChoice = scanner.nextInt();
                scanner.nextLine();

                if (userChoice == 1) {
                    // System.out.print("Available User IDs: ");
                    // for (User u : userManager.getAllUsers()) {
                    //     if (u.id != loggedInUser.id) {
                    //         System.out.print(u.id + " ");
                    //     }
                    // }
                    // System.out.println();

                    System.out.print("Enter contact User ID: ");
                    int targetId = scanner.nextInt();
                    scanner.nextLine();

                    if (targetId == loggedInUser.id) {
                        System.out.println("You cannot add yourself as a contact!");
                    } else {
                        User targetUser = userManager.getUserById(targetId);
                        if (targetUser == null) {
                            System.out.println("User with ID " + targetId + " not found!");
                        } else {
                            boolean alreadyExists = false;
                            User.ContactNode current = loggedInUser.contactsHead;
                            while (current != null) {
                                if (current.contact.contactId == targetId) {
                                    alreadyExists = true;
                                    break;
                                }
                                current = current.next;
                            }

                            if (alreadyExists) {
                                System.out.println("This user is already in your contacts!");
                            } else {
                                User.ContactNode newNode = new User.ContactNode(new Contact(targetId, 0));
                                newNode.next = loggedInUser.contactsHead;
                                loggedInUser.contactsHead = newNode;
                                fileManager.saveUsers(userManager.getAllUsers());
                                System.out.println("Contact added successfully! | ID: " + targetId);
                            }
                        }
                    }
                } else if (userChoice == 2) {
                    inboxManager.viewContactsSorted(loggedInUser);

                    System.out.println("\n1. Send a Message");
                    System.out.println("2. Undo Last Sent Message");
                    System.out.println("3. View Sent Messages (Latest to Oldest)");
                    System.out.println("4. Back");
                    System.out.print("Choice: ");
                    int msgChoice = scanner.nextInt();
                    scanner.nextLine();

                    if (msgChoice == 1) {
                        System.out.print("Enter Receiver ID: ");
                        int receiverId = scanner.nextInt();
                        scanner.nextLine();
                        System.out.print("Enter your message: ");
                        String text = scanner.nextLine();

                        messageManager.sendMessage(loggedInUser.id, receiverId, text);
                    } else if (msgChoice == 2) {
                        messageManager.undoLastSentMessage(loggedInUser.id);
                    } else if (msgChoice == 3) {
                        messageManager.viewSentMessages(loggedInUser.id);
                    } else if (msgChoice != 4) {
                        System.out.println("Invalid choice!");
                    }
                } else if (userChoice == 3) {
                    System.out.print("Enter Contact ID to view messages from: ");
                    int contactId = scanner.nextInt();
                    scanner.nextLine(); // bms7 el enter

                    inboxManager.viewReceivedMessages(loggedInUser, contactId);
                } else if (userChoice == 4) {
                    System.out.println("1. View Favorites");
                    System.out.println("2. Add a Message to Favorites");
                    System.out.println("3. Remove Oldest Favorite");
                    System.out.print("Choice: ");
                    int favChoice = scanner.nextInt();
                    scanner.nextLine();

                    if (favChoice == 1) {
                        inboxManager.viewFavorites();
                    } else if (favChoice == 2) {
                        if (loggedInUser.receivedMessages.isEmpty()) {
                            System.out.println("No received messages to favorite!");
                        } else {
                            // b3red el rasayel b arqam
                            for (int i = 0; i < loggedInUser.receivedMessages.size(); i++) {
                                System.out.println((i + 1) + ". " + loggedInUser.receivedMessages.get(i));
                            }
                            System.out.print("Enter message number to favorite: ");
                            int msgNum = scanner.nextInt();
                            scanner.nextLine();

                            if (msgNum >= 1 && msgNum <= loggedInUser.receivedMessages.size()) {
                                Message selected = loggedInUser.receivedMessages.get(msgNum - 1);
                                inboxManager.addFavorite(selected);
                            } else {
                                System.out.println("Invalid message number!");
                            }
                        }
                    } else if (favChoice == 3) {
                        inboxManager.removeOldestFavorite();
                    }
                } else if (userChoice == 5) {
                    fileManager.saveUsers(userManager.getAllUsers());
                    fileManager.saveMessages(userManager.getAllUsers());
                    fileManager.saveFavorites(inboxManager.favorites);
                    System.out.println("Logged out successfully!");
                }
                System.out.println("----------------------------------------");
            }
        } else if (choice == 1 || choice == 2) {
            System.out.println("Invalid Username or Password");
        }
        scanner.close();
    }
}

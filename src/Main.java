import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        UserManager userManager = new UserManager(); //b3ml object mn el UserManager 3shan a'dar astd3i el methods bta3ti mn hnak
        FileManager fileManager = new FileManager();
        userManager.restoreUsers(fileManager.loadUsers());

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
            if (isRegistered){
                fileManager.saveUsers(userManager.getAllUsers());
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

            
        }else if (choice == 3) {
            System.out.println("See you later!");
        }
         else {
            System.out.println("Enter a valid number!");
        }
        //hna bnt'kd mn el en el user mwgod f3la wla msh mwgod 3ndi
            if (loggedInUser != null) {
                System.out.println("Login Successful! Welcome " + loggedInUser.username);
                System.out.println("Your ID is: " + loggedInUser.id);
                int userChoice = 0;
                while (userChoice != 5) {
                    System.out.println("1. Add a Contact");
                    System.out.println("2. View Contacts and Send a Message");
                    System.out.println("3. View Received Messages");
                    System.out.println("4: View Favourite Messages");
                    System.out.println("5: Logout!");
                    System.out.println("Enter your Choice: ");
                    userChoice = scanner.nextInt();
                    scanner.nextLine();

                    if (userChoice == 1) {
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
                                System.out.println("Contact added successfully! (" + targetUser.username + " | ID: " + targetId + ")");
                           }
                         }
                       }
                    }
                   else if (userChoice == 2) {

                    }
                   else if (userChoice == 3) {

                    }
                   else if (userChoice == 4) {

                    }
                   else if (userChoice == 5) {
                        fileManager.saveUsers(userManager.getAllUsers());
                        System.out.println("Logged out successfully!");
                    }
                }
            }else if (choice == 1 || choice == 2) {
                System.out.println("Invalid Username or Password");
            }
        scanner.close();
    }
}
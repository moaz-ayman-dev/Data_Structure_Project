public class UserManager {

    public User getUserById(int id) {
        UserNode current = usersHead;
        while (current != null) {
            if (current.user.id == id) {
                return current.user;
            }
            current = current.next;
        }
        return null;
    }

    private UserNode usersHead; // hna en el usersHead bdayt el singly linked list ll users
    private int nextID; // enma hna el nextID rkm mmyz lkl user bdayta mn 100

    private static class UserNode { //hna el UserNode dh node da5lya btshel data ele hya el user w next pointer ll node ele b3diha
        User user;
        UserNode next;

        UserNode(User user) {
            this.user = user;
            this.next = null;
        }
    }
    public UserManager() {
        this.usersHead = null;
        this.nextID = 100;
    }
    public boolean registerUser(String username, String password) {

        if (username == null || password == null || username.isEmpty() || password.isEmpty()) { // hna brdo bnshyk abl ay bdaya f el loop
            System.out.println("Invalid Input! Please try again.");
            return false;
        }

         UserNode current = usersHead; //hna bnsb el current bbdayt el linked list ele hya usersHead
        while (current != null) { //tol ma el current msh null yb'a las f 3kda mshfnhash lsa f el list n5sh b;a w n3ml el loop bta3tna w kman 3han lma nwsl ll a5r ntl3 mn el loop klha
            if (current.user.username.equals(username)) { //hna 3shan bn3ml 7sab gded lazm ashof hl feh nfs el username wla la 3shan mynf3sh yb'a 3ndi nfs el username
                System.out.println("Username already taken!");
                return false;
            }
            current = current.next; //tyb lma nnsb awl node ll user el gdid yb'a kda n5le el current yb'a el node el gdida el b3diha
        }
        User newUser = new User(nextID, username, password); //hna b'a bnadi 3la el constructor bta3 el class User 3shan n3ml user gdid in memory
                                                             //tb leh eltrtib dh? 3shan td5l el 7aga beltrtib el mazbot bta3 el user id thma username thma password
        System.out.println("Registered! Your ID is: " + newUser.id);
        nextID ++; //hna b'a bn3ml ID gdid ll mst5dm el gdid ele hy5sh b3d el user ele lsa m3mol f el user el b3d dh ya5d b'a ID 101 w hakza

        UserNode newNode = new UserNode(newUser);//bn7t User el gdid da5l 3o'da UserNode lrbtha bel linked list

        if (usersHead == null) { //hna b'a m3naha en mfesh wla mst5dm etsgl abl kda w dh awl mst5dm f el brnamg
            usersHead = newNode; // w fe el 7ala dh y3ndi el 3okda el gdida dh btb'a hya bdayt el ka'ma (el head y3ni)
        } else { // hna b'a en asla el ka'ma feha mst5dm belf3l y3ni kani ana el user el tani ele by3ml register
            UserNode tail = usersHead; //hna bn3ml el tail 3shan nbthbt e7na bad'en mnen w ray7en mnen
            while (tail.next != null) { //by'lk hna y3ni ma dam f 3kda b3d el tail yb;a lsa mkmlen
                tail = tail.next; //n5li b'a el tail yro7 lle b3do w hakza
            }
            tail.next = newNode; //hna b'a bnrbt a5r 3kda b el 3kda el gdida w bkda tb;a a5r 3nsr gdid f el ka'ma
        }
        return true; //dh lazmtha enha t3rf el Main en 5las el register et3ml
    }
    public User loginUser(String username,String password) { //hna ktbt User as a method 3shan a''dr arg3 kym zy null aw current.user
        if (username == null || password == null) {
            return null; // dh zay check up abl ma abd' el class en el user ktb el username w el password
        }
        UserNode current = usersHead; //hna bt5lene abd' mn awl node
        while (current != null) {
            if (current.user.username.equals(username)) {
                if (current.user.password.equals(password)){
                    return current.user;
                } else {
                    System.out.println("Invalid password!");
                   return null;
                }
            } current = current.next; //hna 3mlt dh a5r 5twa f while loop 3shan law awl user mtl3sh el user el sa7 fhy5leni ekml el list klha el awl abl ma atl3 mnha
        }
        System.out.println("User not found!");
        return null; // hna 3mltha bra 3shan yb'a m3na kda ene lfet 3la kl el loop w ml'tsh el user f yrg3 null
    }
    public java.util.List<User> getAllUsers() {
    java.util.List<User> list = new java.util.ArrayList<>();
    UserNode current = usersHead;
    while (current != null) {
        list.add(current.user);
        current = current.next;
    }
    return list;
}

public void restoreUsers(java.util.List<User> users) {
    usersHead = null;
    nextID = 100;
    UserNode tail = null;
    for (User u : users) {
        UserNode node = new UserNode(u);
        if (usersHead == null) {
            usersHead = node;
            tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        if (u.id >= nextID) {
            nextID = u.id + 1;
        }
    }
}
}

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        try {
            // Reuse Hotel's Scanner instance -- having two separate Scanner
            // objects wrapping System.in causes them to fight over the same
            // buffered input and silently drop keystrokes/tokens.
            Scanner sc = Hotel.sc;
            int ch, ch2;
            char wish;

            x: do {
                System.out.println(
                        "\nEnter your choice :\n1.Display room details\n2.Display room availability \n3.Book\n4.Order food\n5.Checkout\n6.Exit\n");
                ch = sc.nextInt();
                switch (ch) {
                    case 1:
                        System.out.println(
                                "\nChoose room type :\n1.Luxury Double Room \n2.Deluxe Double Room \n3.Luxury Single Room \n4.Deluxe Single Room\n");
                        ch2 = sc.nextInt();
                        Hotel.features(ch2);
                        break;
                    case 2:
                        System.out.println(
                                "\nChoose room type :\n1.Luxury Double Room \n2.Deluxe Double Room \n3.Luxury Single Room\n4.Deluxe Single Room\n");
                        ch2 = sc.nextInt();
                        Hotel.availability(ch2);
                        break;
                    case 3:
                        System.out.println(
                                "\nChoose room type :\n1.Luxury Double Room \n2.Deluxe Double Room \n3.Luxury Single Room\n4.Deluxe Single Room\n");
                        ch2 = sc.nextInt();
                        Hotel.bookroom(ch2);
                        break;
                    case 4:
                        System.out.print("Room Number -");
                        ch2 = sc.nextInt();
                        int rtype4 = Hotel.getRoomType(ch2);
                        if (rtype4 == -1)
                            System.out.println("Room doesn't exist");
                        else
                            Hotel.order(ch2, rtype4);
                        break;
                    case 5:
                        System.out.print("Room Number -");
                        ch2 = sc.nextInt();
                        int rtype5 = Hotel.getRoomType(ch2);
                        if (rtype5 == -1)
                            System.out.println("Room doesn't exist");
                        else
                            Hotel.deallocate(ch2, rtype5);
                        break;
                    case 6:
                        break x;
                }

                System.out.println("\nContinue : (y/n)");
                wish = sc.next().charAt(0);
                if (!(wish == 'y' || wish == 'Y' || wish == 'n' || wish == 'N')) {
                    System.out.println("Invalid Option");
                    System.out.println("\nContinue : (y/n)");
                    wish = sc.next().charAt(0);
                }

            } while (wish == 'y' || wish == 'Y');

            System.out.println("\nAll data has been saved to the database. Goodbye!");
        } catch (Exception e) {
            System.out.println("Not a valid input");
        }
    }
}

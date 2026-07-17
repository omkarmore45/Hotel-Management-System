import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Hotel
{
    static Scanner sc = new Scanner(System.in);

    // Room number ranges, matching schema.sql:
    //  1: Luxury Double  -> rooms 1-10
    //  2: Deluxe Double  -> rooms 11-30
    //  3: Luxury Single  -> rooms 31-40
    //  4: Deluxe Single  -> rooms 41-60

    /** Looks up which room_type a given room number belongs to, or -1 if the room doesn't exist. */
    static int getRoomType(int roomNo)
    {
        String sql = "SELECT room_type FROM rooms WHERE room_no=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, roomNo);
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                    return rs.getInt("room_type");
            }
        }
        catch (SQLException e)
        {
            System.out.println("Database error: " + e.getMessage());
        }
        return -1;
    }

    static void CustDetails(int i, int rn)
    {
        String name, contact, gender;
        String name2 = null, contact2 = null, gender2 = null;
        System.out.print("\nEnter customer name: ");
        name = sc.next();
        System.out.print("Enter contact number: ");
        contact = sc.next();
        System.out.print("Enter gender: ");
        gender = sc.next();
        if (i < 3)
        {
            System.out.print("Enter second customer name: ");
            name2 = sc.next();
            System.out.print("Enter contact number: ");
            contact2 = sc.next();
            System.out.print("Enter gender: ");
            gender2 = sc.next();
        }

        String sql = "UPDATE rooms SET is_booked=1, guest1_name=?, guest1_contact=?, guest1_gender=?, " +
                     "guest2_name=?, guest2_contact=?, guest2_gender=? WHERE room_no=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, name);
            ps.setString(2, contact);
            ps.setString(3, gender);
            ps.setString(4, name2);
            ps.setString(5, contact2);
            ps.setString(6, gender2);
            ps.setInt(7, rn);
            ps.executeUpdate();
        }
        catch (SQLException e)
        {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    static void bookroom(int i)
    {
        int rn;
        System.out.println("\nChoose room number from : ");
        String sql = "SELECT room_no FROM rooms WHERE room_type=? AND is_booked=0 ORDER BY room_no";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, i);
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                    System.out.print(rs.getInt("room_no") + ",");
            }
        }
        catch (SQLException e)
        {
            System.out.println("Database error: " + e.getMessage());
            return;
        }

        System.out.print("\nEnter room number: ");
        try
        {
            rn = sc.nextInt();
            if (getRoomType(rn) != i)
                throw new NotAvailable();
            CustDetails(i, rn);
        }
        catch (Exception e)
        {
            System.out.println("Invalid Option");
            return;
        }
        System.out.println("Room Booked");
    }

    static void features(int i)
    {
        switch (i)
        {
            case 1: System.out.println("Number of double beds : 1\nAC : Yes\nFree breakfast : Yes\nCharge per day:4000 ");
                break;
            case 2: System.out.println("Number of double beds : 1\nAC : No\nFree breakfast : Yes\nCharge per day:3000  ");
                break;
            case 3: System.out.println("Number of single beds : 1\nAC : Yes\nFree breakfast : Yes\nCharge per day:2200  ");
                break;
            case 4: System.out.println("Number of single beds : 1\nAC : No\nFree breakfast : Yes\nCharge per day:1200 ");
                break;
            default:
                System.out.println("Enter valid option");
                break;
        }
    }

    static void availability(int i)
    {
        int count = 0;
        String sql = "SELECT COUNT(*) AS c FROM rooms WHERE room_type=? AND is_booked=0";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, i);
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                    count = rs.getInt("c");
            }
        }
        catch (SQLException e)
        {
            System.out.println("Database error: " + e.getMessage());
            return;
        }
        System.out.println("Number of rooms available : " + count);
    }

    static float roomCharge(int rtype)
    {
        switch (rtype)
        {
            case 1: return 4000;
            case 2: return 3000;
            case 3: return 2200;
            case 4: return 1200;
            default: return 0;
        }
    }

    static void bill(int rn, int rtype)
    {
        double amount = roomCharge(rtype);
        System.out.println("\n*******");
        System.out.println(" Bill:-");
        System.out.println("*******");
        System.out.println("\nRoom Charge - " + (int) amount);
        System.out.println("\n===============");
        System.out.println("Food Charges:- ");
        System.out.println("===============");
        System.out.println("Item   Quantity    Price");
        System.out.println("-------------------------");

        String sql = "SELECT item_name, quantity, price FROM food_orders WHERE room_no=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, rn);
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    amount += rs.getFloat("price");
                    String format = "%-10s%-10s%-10s%n";
                    System.out.printf(format, rs.getString("item_name"), rs.getInt("quantity"), rs.getFloat("price"));
                }
            }
        }
        catch (SQLException e)
        {
            System.out.println("Database error: " + e.getMessage());
        }
        System.out.println("\nTotal Amount- " + amount);
    }

    static void deallocate(int rn, int rtype)
    {
        boolean booked = false;
        String guestName = null;
        String checkSql = "SELECT is_booked, guest1_name FROM rooms WHERE room_no=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(checkSql))
        {
            ps.setInt(1, rn);
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    booked = rs.getBoolean("is_booked");
                    guestName = rs.getString("guest1_name");
                }
            }
        }
        catch (SQLException e)
        {
            System.out.println("Database error: " + e.getMessage());
            return;
        }

        if (!booked)
        {
            System.out.println("Empty Already");
            return;
        }
        System.out.println("Room used by " + guestName);
        System.out.println("Do you want to checkout ?(y/n)");
        char w = sc.next().charAt(0);
        if (w == 'y' || w == 'Y')
        {
            bill(rn, rtype);
            String deleteFood = "DELETE FROM food_orders WHERE room_no=?";
            String resetRoom = "UPDATE rooms SET is_booked=0, guest1_name=NULL, guest1_contact=NULL, " +
                                "guest1_gender=NULL, guest2_name=NULL, guest2_contact=NULL, guest2_gender=NULL " +
                                "WHERE room_no=?";
            try (Connection con = DBConnection.getConnection())
            {
                try (PreparedStatement ps = con.prepareStatement(deleteFood))
                {
                    ps.setInt(1, rn);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(resetRoom))
                {
                    ps.setInt(1, rn);
                    ps.executeUpdate();
                }
                System.out.println("Deallocated succesfully");
            }
            catch (SQLException e)
            {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    static void order(int rn, int rtype)
    {
        boolean booked = false;
        String checkSql = "SELECT is_booked FROM rooms WHERE room_no=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(checkSql))
        {
            ps.setInt(1, rn);
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                    booked = rs.getBoolean("is_booked");
            }
        }
        catch (SQLException e)
        {
            System.out.println("Database error: " + e.getMessage());
            return;
        }

        if (!booked)
        {
            System.out.println("\nRoom not booked");
            return;
        }

        try
        {
            System.out.println("\n==========\n   Menu:  \n==========\n\n1.Sandwich\tRs.50\n2.Pasta\t\tRs.60\n3.Noodles\tRs.70\n4.Coke\t\tRs.30\n");
            char wish;
            do
            {
                int itemNo = sc.nextInt();
                System.out.print("Quantity- ");
                int qty = sc.nextInt();
                float price = Food.priceFor(itemNo, qty);
                String name = Food.nameFor(itemNo);

                String insert = "INSERT INTO food_orders (room_no, item_no, item_name, quantity, price) VALUES (?,?,?,?,?)";
                try (Connection con = DBConnection.getConnection();
                     PreparedStatement ps = con.prepareStatement(insert))
                {
                    ps.setInt(1, rn);
                    ps.setInt(2, itemNo);
                    ps.setString(3, name);
                    ps.setInt(4, qty);
                    ps.setFloat(5, price);
                    ps.executeUpdate();
                }

                System.out.println("Do you want to order anything else ? (y/n)");
                wish = sc.next().charAt(0);
            } while (wish == 'y' || wish == 'Y');
        }
        catch (SQLException e)
        {
            System.out.println("Database error: " + e.getMessage());
        }
        catch (Exception e)
        {
            System.out.println("Cannot be done");
        }
    }
}

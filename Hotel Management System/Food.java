class Food
{
    int itemNo;
    String itemName;
    int quantity;
    float price;

    Food(int itemNo, String itemName, int quantity, float price)
    {
        this.itemNo = itemNo;
        this.itemName = itemName;
        this.quantity = quantity;
        this.price = price;
    }

    // Menu prices, kept in one place so booking and ordering agree.
    static float priceFor(int itemNo, int quantity)
    {
        switch (itemNo)
        {
            case 1: return quantity * 50;
            case 2: return quantity * 60;
            case 3: return quantity * 70;
            case 4: return quantity * 30;
            default: return 0;
        }
    }

    static String nameFor(int itemNo)
    {
        String[] list = {"Sandwich", "Pasta", "Noodles", "Coke"};
        if (itemNo >= 1 && itemNo <= list.length)
            return list[itemNo - 1];
        return "Unknown";
    }
}

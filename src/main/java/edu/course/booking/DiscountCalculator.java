package edu.course.booking;

public class DiscountCalculator {

    public int calculateDiscount(CustomerType customerType,int orderCount,boolean newsletter) {


        if (customerType == null)
            throw new IllegalArgumentException();

        if (orderCount < 0)
            throw new IllegalArgumentException();

        if (customerType == CustomerType.NEW && orderCount >= 10)
            throw new IllegalArgumentException();


        int discount = 5;

        if(newsletter == true)
            discount +=2;

        if(customerType==CustomerType.NEW) {
            discount = discount;
        }
        else if (customerType==CustomerType.REGULAR)
        {
            discount += 3;
        }

        else if (customerType==CustomerType.PREMIUM)
        {
            discount += 5;
        }

        if(orderCount>=10)
        {
            discount+=5;
        }

        if(discount>15)
        {
            discount=15;
        }

        return discount;
    }
}

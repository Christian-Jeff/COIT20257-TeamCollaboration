package shared;

/**
 * OlderCouple class represents a registered older couple
 * in the IGFSS prototype. This class extends Member and
 * adds the number of years the couple has been married.
 */
public class OlderCouple extends Member {
    
    // Number of years the couple has been married
    private int yearsMarried;
    
    /**
     * Default constructor.
     * Creates an empty OlderCouple object.
     */
    public OlderCouple() {
    }
    
    /**
     * Parameterised constructor.
     * Creates an OlderCouple object with all member details
     * and years married information.
     * 
     * @param fidn the family identification number
     * @param spouse1Name the name of the first spouse
     * @param spouse2Name the name of the second spouse
     * @param phone1 the phone number of the first spouse
     * @param phone2 the phone number of the second spouse
     * @param email1 the email address of the first spouse
     * @param email2 the email address of the second spouse
     * @param address the residential address of the family
     * @param yearsMarried the number of years married
     */
    public OlderCouple(String fidn, String spouse1Name, String spouse2Name,
            String phone1, String phone2, String email1, String email2,
            String address, int yearsMarried) {
        super(fidn, spouse1Name, spouse2Name, phone1, phone2, email1, email2, address);
        this.yearsMarried = yearsMarried;
    }
    
    /**
     * Returns the number of years married.
     * 
     * @return the years married
     */
    public int getYearsMarried() {
        return yearsMarried;
    }
    
    /**
     * Sets the number of years married.
     * 
     * @param yearsMarried the years married to set
     */
    public void setYearsMarried(int yearsMarried) {
        this.yearsMarried = yearsMarried;
    }
    
    /**
     * Returns the older couple details in a readable format.
     * 
     * @return formatted older couple information
     */
    @Override
    public String toString() {
        return super.toString() + "\n"
                + "Years Married: " + yearsMarried;
    }
}

package shared;

import java.io.Serializable;
/**
 * Member is the superclass for all family member records
 * in the IGFSS prototype. It stores the shared details
 * of registered family groups, such as FIDN, spouse names,
 * contact numbers, email addresses, and home address.
 * This class implements Serializable so that member objects
 * can be transferred through streams and saved in binary files.
 */
public class Member implements Serializable {
    
    // Family Identification Number
    private String fidn;
    
    // Name of the first spouse
    private String spouse1Name;
    
    // Name of the second spouse
    private String spouse2Name;
    
    // Contact phone number of the first spouse
    private String phone1;
    
    // Contact phone number of the second spouse
    private String phone2;
    
    // Email address of the first spouse
    private String email1;
    
    // Email address of the second spouse
    private String email2;
    
    // Residential address of the family
    private String address;

    // Password for login (stored as plain text here; server will handle encryption)
    private String password;
    
    /**
     * Default constructor.
     * Creates an empty Member object.
     */
    public Member() {
        
    }
    
    /**
     * Parameterised constructor.
     * Creates a Member object with all common member details.
     * 
     * @param fidn the family identification number
     * @param spouse1Name the name of the first spouse
     * @param spouse2Name the name of the second spouse
     * @param phone1 the phone number of the first spouse
     * @param phone2 the phone number of the second spouse
     * @param email1 the email address of the first spouse
     * @param email2 the email address of the second spouse
     * @param address the residential address of the family
     */
    public Member(String fidn, String spouse1Name, String spouse2Name, String phone1,
            String phone2, String email1, String email2, String address) {
    this.fidn = fidn;
    this.spouse1Name = spouse1Name;
    this.spouse2Name = spouse2Name;
    this.phone1 = phone1;
    this.phone2 = phone2;
    this.email1 = email1;
    this.email2 = email2;
    this.address = address;
        
    }

    /**
     * Returns the family identification number.
     * 
     * @return the FIDN
     */
    public String getFidn() {
        return fidn;
    }

    /**
     * Sets the family identification number.
     * 
     * @param fidn the FIDN to set
     */
    public void setFidn(String fidn) {
        this.fidn = fidn;
    }

    /**
     * Returns the name of the first spouse.
     * 
     * @return the first spouse's name
     */
    public String getSpouse1Name() {
        return spouse1Name;
    }

    /**
     * Sets the name of the first spouse.
     * 
     * @param spouse1Name the first spouse's name to set
     */
    public void setSpouse1Name(String spouse1Name) {
        this.spouse1Name = spouse1Name;
    }

    /**
     * Returns the name of the second spouse.
     * 
     * @return the second spouse's name
     */
    public String getSpouse2Name() {
        return spouse2Name;
    }

    /**
     * Sets the name of the second spouse.
     * 
     * @param spouse2Name the second spouse's name to set
     */
    public void setSpouse2Name(String spouse2Name) {
        this.spouse2Name = spouse2Name;
    }

    /**
     * Returns the phone number of the first spouse.
     * 
     * @return the first spouse's phone number
     */
    public String getPhone1() {
        return phone1;
    }

    /**
     * Sets the phone number of the first spouse.
     * 
     * @param phone1 the first spouse's phone number to set
     */
    public void setPhone1(String phone1) {
        this.phone1 = phone1;
    }

    /**
     * Returns the phone number of the second spouse.
     * 
     * @return the second spouse's phone number
     */
    public String getPhone2() {
        return phone2;
    }

    /**
     * Sets the phone number of the second spouse.
     * 
     * @param phone2 the second spouse's phone number to set
     */
    public void setPhone2(String phone2) {
        this.phone2 = phone2;
    }

    /**
     * Returns the email address of the first spouse.
     * 
     * @return the first spouse's email address
     */
    public String getEmail1() {
        return email1;
    }

    /**
     * Sets the email address of the first spouse.
     * 
     * @param email1 the first spouse's email address to set
     */
    public void setEmail1(String email1) {
        this.email1 = email1;
    }

    /**
     * Returns the email address of the second spouse.
     * 
     * @return the second spouse's email address
     */
    public String getEmail2() {
        return email2;
    }

    /**
     * Sets the email address of the second spouse.
     * 
     * @param email2 the second spouse's email address to set
     */
    public void setEmail2(String email2) {
        this.email2 = email2;
    }

    /**
     * Returns the residential address of the family.
     * 
     * @return the family address
     */
    public String getAddress() {
        return address;
    }

    /**
     * Sets the residential address of the family.
     * 
     * @param address the family address to set
     */
    public void setAddress(String address) {
        this.address = address;
    }
    
    /**
     * Returns member details in a readable multi-line format.
     * 
     * @return formatted member information
     */
    @Override
    public String toString() {
        return "FIDN: " + fidn + "\n"
                + " Spouse 1: " + spouse1Name + "\n"
                + " Spouse 2: " + spouse2Name + "\n"
                + " Phone 1: " + phone1 + "\n"
                + " Phone 2: " + phone2 + "\n"
                + " Email 1: " + email1 + "\n"
                + " Email 2: " + email2 + "\n"
                + " Address: " + address + "\n"
                + " Password: " + (password != null ? "[set]" : "[not set]"); 
    }   

    /**
     * Returns the member's password.
     *
     * @return the password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the member's password.
     *
     * @param password the password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }
}

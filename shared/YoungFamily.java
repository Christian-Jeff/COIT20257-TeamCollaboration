package shared;

/**
 * YoungFamily class represents a registered young family
 * in the IGFSS prototype. This class extends Member and
 * stores up to four Child objects for the family.
 */
public class YoungFamily extends Member {
    
    // Array used to store child objects in the family
    private Child[] children;
    
    // Number of children currently stored in the array
    private int childCount;
    
    /**
     * Default constructor.
     * Creates an empty YoungFamily object with space
     * for up to four children.
     */
    public YoungFamily() {
        children = new Child[4];
        childCount = 0;
    }
    
    /**
     * Parameterised constructor.
     * Creates a YoungFamily object with common member details
     * and initialises storage for up to four children.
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
    public YoungFamily(String fidn, String spouse1Name, String spouse2Name,
            String phone1, String phone2, String email1, String email2,
            String address) {
        super(fidn, spouse1Name, spouse2Name, phone1, phone2, email1, email2, address);
        children = new Child[4];
        childCount = 0;
    }
    
    /**
     * Adds a child to the family if the maximum number
     * of children has not been reached.
     * 
     * @param child the Child object to add
     */
    public void addChild(Child child) {
        if (childCount < 4) {
            children[childCount] = child;
            childCount++;
        }
    }
    
    /**
     * Returns the array of children.
     * 
     * @return the children array
     */
    public Child[] getChildren() {
        return children;
    }
    
    /**
     * Returns the number of children in the family.
     * 
     * @return the child count
     */
    public int getChildCount() {
        return childCount;
    }
    
    /**
     * Returns the young family details in a readable format,
     * including child information if available.
     * 
     * @return formatted young family information
     */
    @Override
    public String toString() {
        String result = super.toString() + "\n"
                + "Number of Children: " + childCount;
        
        if (childCount > 0) {
            result += "\nChildren Details:";
            for (int i = 0; i < childCount; i++) {
                result += "\nChild " + (i + 1) + ": " + children[i];
            }
        }
        
        return result;
    }
}

package Security;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UnsupportedEncodingException;
import java.security.*; 
import java.util.*; 
import javax.crypto.*; 
import javax.crypto.spec.SecretKeySpec;

//The class consists of all the static methods for the security actions of this project
public class SecurityUtil {

    //The method to read in public or private keys from a seriailzaed key container (.ser file) 
    public static HashMap ReadinKeys(String Keyfile) {
        FileInputStream pfin = null;
        try {
            pfin = new FileInputStream(Keyfile);
            ObjectInputStream obin= new ObjectInputStream(pfin);
            HashMap keys = (HashMap)obin.readObject();
            obin.close();
            pfin.close();
            return keys;
        } catch (FileNotFoundException ex) {
            System.out.println("Exception in ReadinKeys(): "+ex.getMessage()+"\n");
        } catch (IOException | ClassNotFoundException ex) {
            System.out.println("Exception in readinKeys(): "+ex.getMessage()+"\n");
        } finally {
            try {
                pfin.close();
            } catch (IOException ex) {
                System.out.println("Exception in readinKeys(): "+ex.getMessage()+"\n");
            }
        }
        throw new RuntimeException();
    }
    
    //Generate a random alpha numeric Base64 string to a certain length n 
    public static String RandomAlphaNumericString(int n) { 
        //The character pool to generate a random alpha numeric string 
        String AlphaNumericString = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
                        + "0123456789"
                        + "abcdefghijklmnopqrstuvxyz"
                        +"+/"; 
        StringBuilder sb = new StringBuilder(n); 
        for (int i = 0; i < n; i++) { 
            int index = (int)(AlphaNumericString.length()*Math.random()); 
            sb.append(AlphaNumericString.charAt(index)); 
        } 
        return sb.toString(); 
    }
    
    //Asymmetrical encryption; the result is Base64 string
    public static String asyEncrypt(String message, Key pk) {
        String etext=new String();
        try {
            Cipher cipher = Cipher.getInstance("RSA");
            cipher.init(Cipher.ENCRYPT_MODE, pk);
            byte [] cipherData = cipher.doFinal(message.getBytes("UTF-8"));
            etext=Base64.getEncoder().encodeToString(cipherData);
        } catch (NoSuchAlgorithmException | NoSuchPaddingException | 
                InvalidKeyException | UnsupportedEncodingException | 
                IllegalBlockSizeException | BadPaddingException ex) {
            System.out.println("Exception in asyEncrypt(): "+ex.getMessage());
        }
        return etext;
    }

    //Asymmetrical decryption; the result is normal string
    public static String asyDecrypt(String message, Key prik) {
        String ptext=new String();
        try {
            byte [] msgbytes=Base64.getDecoder().decode(message);
            Cipher cipher = Cipher.getInstance("RSA");
            cipher.init(Cipher.DECRYPT_MODE, prik, cipher.getParameters());
            ptext=new String(cipher.doFinal(msgbytes));
        } catch (NoSuchAlgorithmException | NoSuchPaddingException | 
                InvalidKeyException | InvalidAlgorithmParameterException | 
                IllegalBlockSizeException | BadPaddingException ex) {
            System.out.println("Exception in asyDecrypt(): "+ex.getMessage());
        }
        return ptext;
    }
    
    //The method to generate a session key
    public static SecretKey SecretKeyGen() {
        try {
            KeyGenerator KeyGen=KeyGenerator.getInstance("AES");
            KeyGen.init(128);
            return KeyGen.generateKey();
        } catch (NoSuchAlgorithmException ex) {
            System.out.println("Exception in ICentre() : "+ex.getMessage()+"\n");
        }
        throw new RuntimeException();
    }

    //Convert a symmetrical (session) key to a Base64 string to 
    public static String keytoB64String(SecretKey sKey) {
        return Base64.getEncoder().encodeToString(sKey.getEncoded());
    }    

    //Encrypt a session key from SecretKey to a string
    public static String EncryptSessionKey(SecretKey SessionKey, PublicKey pubkey) {
        //Convert the session key to a string
         String SessionKeyString=SecurityUtil.keytoB64String(SessionKey);
        //Encypt the session key string 
        return SecurityUtil.asyEncrypt(SessionKeyString, pubkey);
    }

    //Convert  a private key to a Base64 string
    public static String priKeytoB64String(PrivateKey priKey) {
        return Base64.getEncoder().encodeToString(priKey.getEncoded());
    }

    //Decrypt the session key from a string to a SecretKey
    public static SecretKey DecryptSessionKey(String CipherSessionKeyString, PrivateKey prikey) {
        //The session key in plain string
        String SessionKeyString=SecurityUtil.asyDecrypt(CipherSessionKeyString, prikey);
        //Convert the session key string to key
        return SecurityUtil.B64StringTokey(SessionKeyString);
    }

    //Convert a Base64 string to a symmetrical (session) key
    public static SecretKey B64StringTokey(String kString)  {
        byte[] bytekey  = Base64.getDecoder().decode(kString);
        return new SecretKeySpec(bytekey , 0, bytekey.length, "AES");
    }

    //Encrypt (Symmetrical) an object by a session key to a Base64 string
    public static String SymEncryptObj(Object obj, SecretKey sessionKey) {
        byte [] ObjectBytes=SecurityUtil.convertObjectToBytes(obj);
        String ObjectString=SecurityUtil.SymEncrypt(ObjectBytes, sessionKey);
        return ObjectString;
    }

    //Convert any objects to a byte array
    public static byte[] convertObjectToBytes(Object obj) {
      ByteArrayOutputStream boas = new ByteArrayOutputStream();
      try (ObjectOutputStream ois = new ObjectOutputStream(boas)) {
        ois.writeObject(obj);
        return boas.toByteArray();
      } catch (IOException ioe) {
        ioe.printStackTrace();
      }
      throw new RuntimeException();
  }

    //Symmetrical encryption; the result is Base64 string
    public  static String SymEncrypt(byte[] message, Key sk) {
        String ctext=new String();
        try {
            Cipher aesCipher = Cipher.getInstance("AES");
            aesCipher.init(Cipher.ENCRYPT_MODE, sk);
            ctext=Base64.getEncoder().encodeToString(aesCipher.doFinal(message));
        } catch (NoSuchAlgorithmException | NoSuchPaddingException | 
                InvalidKeyException | IllegalBlockSizeException | BadPaddingException ex) {
            System.out.println("Exception in SymEncrypt(): "+ex.getMessage());
        }
        return ctext;
    }

    //Decrypt (Symmetrical) a Base64 string to an object
    public static Object SymDecryptObj(String ObjectString, SecretKey sessionKey) {
        byte[] ObjectBytes=SecurityUtil.SymDecrypt((String)ObjectString, sessionKey);
        //Conver the byte array format into object format
        Object obj=SecurityUtil.convertBytesToObject(ObjectBytes);
        return obj;
    }
    
    //Symmetrical decryption; the result is byte array
    public static byte[] SymDecrypt(String message, Key sk) {
        byte[] ptext = null;
        try {
            byte [] msgbytes  = Base64.getDecoder().decode(message);
            Cipher aesCipher = Cipher.getInstance("AES");
            aesCipher.init(Cipher.DECRYPT_MODE, sk);
            ptext=aesCipher.doFinal(msgbytes);
        } catch (NoSuchAlgorithmException | NoSuchPaddingException | 
                InvalidKeyException | IllegalBlockSizeException | BadPaddingException ex) {
            System.out.println("Exception in SymDecrypt(): "+ex.getMessage());
        }
        return ptext;
    }
    
    //Convert the byte array format to the object format
    public static Object convertBytesToObject(byte[] bytes) {
      InputStream is = new ByteArrayInputStream(bytes);
      try (ObjectInputStream ois = new ObjectInputStream(is)) {
        return ois.readObject();
      } catch (IOException | ClassNotFoundException ioe) {
        ioe.printStackTrace();
      }
      throw new RuntimeException();
  }

    //Convert  a public key to a Base64 string
    public static String pubKeytoB64String(PublicKey pKey) {
        return Base64.getEncoder().encodeToString(pKey.getEncoded());
    }


}


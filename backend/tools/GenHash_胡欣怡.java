import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenHash_胡欣怡 {
    public static void main(String[] args) {
        BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
        String h = enc.encode("123456");
        System.out.println("HASH=" + h);
        System.out.println("LEN=" + h.length());
        System.out.println("VERIFY=" + enc.matches("123456", h));
    }
}

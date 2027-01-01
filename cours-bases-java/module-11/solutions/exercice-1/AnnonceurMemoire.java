import java.util.ArrayList;
import java.util.List;

public class AnnonceurMemoire implements Annonceur {
    private final List<String> messages = new ArrayList<>();

    @Override
    public void annoncer(String message) {
        messages.add(message);
    }

    public List<String> getMessages() {
        return messages;
    }
}

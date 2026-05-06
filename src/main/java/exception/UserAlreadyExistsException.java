package exception;

public class UserAlreadyExistsException extends BankingException {
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}

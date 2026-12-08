package frenchchic.model;

/**
 * Valide les informations saisies par l'acheteur avant la validation de la commande.
 */
public final class BuyerInfoValidator {

    public static final String MISSING_INFO_ERROR = "Information(s) manquante(s)";
    public static final String INVALID_PHONE_ERROR = "Numéro de téléphone invalide (10 chiffres attendus)";
    public static final String INVALID_EMAIL_ERROR = "Adresse mail invalide";

    private static final String EMAIL_REGEX = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";

    private BuyerInfoValidator() {
    }

    public static String validate(String lastName, String firstName, String phone,
            String email, String address) {
        if (isBlank(lastName) || isBlank(firstName) || isBlank(phone)
                || isBlank(email) || isBlank(address)) {
            return MISSING_INFO_ERROR;
        }
        if (!isPhoneValid(phone)) {
            return INVALID_PHONE_ERROR;
        }
        if (!isEmailValid(email)) {
            return INVALID_EMAIL_ERROR;
        }
        return null;
    }

    public static boolean isPhoneValid(String phone) {
        if (phone == null) {
            return false;
        }
        String digitsOnly = phone.replace(" ", "");
        return digitsOnly.matches("\\d{10}");
    }

    public static boolean isEmailValid(String email) {
        if (email == null) {
            return false;
        }
        return email.trim().matches(EMAIL_REGEX);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
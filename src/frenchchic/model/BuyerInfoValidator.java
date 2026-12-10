package frenchchic.model;

/**
 * Contrôle des informations saisies par l'acheteur (couche Model) avant l'enregistrement
 * de la commande.
 *
 * Sprint 3 : nouvelle classe. Elle porte les règles métier de format des coordonnées :
 * tous les champs sont obligatoires, le numéro de téléphone doit comporter exactement
 * 10 chiffres (les espaces sont acceptés) et l'adresse mail doit être de la forme
 * nom@domaine.ext. Elle est appelée par PurchaseController.validateOrder() ; si une règle
 * n'est pas respectée, aucune commande n'est créée et aucun stock n'est modifié.
 *
 * Classe utilitaire : elle ne contient que des méthodes statiques et ne s'instancie pas.
 */
public final class BuyerInfoValidator {

    /** Message affiché lorsqu'au moins un champ obligatoire est vide. */
    public static final String MISSING_INFO_ERROR = "Information(s) manquante(s)";
    /** Message affiché lorsque le numéro de téléphone ne comporte pas exactement 10 chiffres. */
    public static final String INVALID_PHONE_ERROR = "Numéro de téléphone invalide (10 chiffres attendus)";
    /** Message affiché lorsque l'adresse mail n'est pas de la forme nom@domaine.ext. */
    public static final String INVALID_EMAIL_ERROR = "Adresse mail invalide";

    /**
     * Expression régulière d'une adresse mail : un seul @, sans espace, suivi d'un domaine
     * contenant au moins un point.
     */
    private static final String EMAIL_REGEX = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";

    /** Constructeur privé : classe utilitaire, non instanciable. */
    private BuyerInfoValidator() {
    }

    /**
     * Vérifie l'ensemble des informations de l'acheteur. Les contrôles sont faits dans
     * cet ordre, et seule la première erreur rencontrée est renvoyée : champs obligatoires,
     * puis numéro de téléphone, puis adresse mail.
     *
     * @param lastName nom de l'acheteur
     * @param firstName prénom de l'acheteur
     * @param phone numéro de téléphone saisi
     * @param email adresse mail saisie
     * @param address adresse de livraison
     * @return null si toutes les informations sont correctes, sinon le message d'erreur à
     *         afficher ({@link #MISSING_INFO_ERROR}, {@link #INVALID_PHONE_ERROR} ou
     *         {@link #INVALID_EMAIL_ERROR})
     */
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

    /**
     * Indique si un numéro de téléphone est valide : une fois les espaces retirés, il doit
     * contenir exactement 10 chiffres (par exemple « 06 12 34 56 78 »).
     *
     * @param phone numéro de téléphone saisi
     * @return true si le numéro est valide, false sinon (y compris s'il vaut null)
     */
    public static boolean isPhoneValid(String phone) {
        if (phone == null) {
            return false;
        }
        String digitsOnly = phone.replace(" ", "");
        return digitsOnly.matches("\\d{10}");
    }

    /**
     * Indique si une adresse mail est valide, c'est-à-dire de la forme nom@domaine.ext
     * (les espaces en début et en fin de saisie sont ignorés).
     *
     * @param email adresse mail saisie
     * @return true si l'adresse est valide, false sinon (y compris si elle vaut null)
     */
    public static boolean isEmailValid(String email) {
        if (email == null) {
            return false;
        }
        return email.trim().matches(EMAIL_REGEX);
    }

    /**
     * Indique si un champ est vide.
     *
     * @param value valeur saisie
     * @return true si la valeur est null, vide ou ne contient que des espaces
     */
    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}

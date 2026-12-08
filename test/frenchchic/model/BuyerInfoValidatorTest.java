package frenchchic.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class BuyerInfoValidatorTest {

    @Test
    public void validate_validInfoWithSpacedPhone_returnsNull() {
        String result = BuyerInfoValidator.validate(
                "Dupont",
                "Marie",
                "06 12 34 56 78",
                "marie.dupont@mail.fr",
                "12 rue des Lilas, 75011 Paris");
        assertNull(result);
    }

    @Test
    public void validate_validInfoWithoutSpacesInPhone_returnsNull() {
        String result = BuyerInfoValidator.validate(
                "Dupont",
                "Marie",
                "0612345678",
                "marie.dupont@mail.fr",
                "12 rue des Lilas, 75011 Paris");
        assertNull(result);
    }

    @Test
    public void validate_missingLastName_returnsMissingInfoMessage() {
        String result = BuyerInfoValidator.validate(
                "   ",
                "Marie",
                "06 12 34 56 78",
                "marie.dupont@mail.fr",
                "12 rue des Lilas, 75011 Paris");
        assertEquals("Information(s) manquante(s)", result);
    }

    @Test
    public void validate_missingAnyRequiredField_returnsMissingInfoMessage() {
        assertEquals("Information(s) manquante(s)", BuyerInfoValidator.validate(
                "Dupont", "", "06 12 34 56 78", "marie.dupont@mail.fr", "12 rue des Lilas"));
        assertEquals("Information(s) manquante(s)", BuyerInfoValidator.validate(
                "Dupont", "Marie", " ", "marie.dupont@mail.fr", "12 rue des Lilas"));
        assertEquals("Information(s) manquante(s)", BuyerInfoValidator.validate(
                "Dupont", "Marie", "06 12 34 56 78", null, "12 rue des Lilas"));
        assertEquals("Information(s) manquante(s)", BuyerInfoValidator.validate(
                "Dupont", "Marie", "06 12 34 56 78", "marie.dupont@mail.fr", "   "));
    }

    @Test
    public void validate_invalidPhone_returnsPhoneErrorMessage() {
        String result = BuyerInfoValidator.validate(
                "Dupont",
                "Marie",
                "06 12 34",
                "marie.dupont@mail.fr",
                "12 rue des Lilas, 75011 Paris");
        assertEquals("Numéro de téléphone invalide (10 chiffres attendus)", result);
    }

    @Test
    public void validate_invalidEmail_returnsEmailErrorMessage() {
        String result = BuyerInfoValidator.validate(
                "Dupont",
                "Marie",
                "06 12 34 56 78",
                "marie.dupont.mail.fr",
                "12 rue des Lilas, 75011 Paris");
        assertEquals("Adresse mail invalide", result);
    }

    @Test
    public void validate_priorityOrder_missingFieldBeforeInvalidPhoneAndEmail() {
        String result = BuyerInfoValidator.validate(
                "",
                "Marie",
                "123",
                "invalide",
                "12 rue des Lilas");
        assertEquals("Information(s) manquante(s)", result);
    }

    @Test
    public void validate_priorityOrder_invalidPhoneBeforeInvalidEmail() {
        String result = BuyerInfoValidator.validate(
                "Dupont",
                "Marie",
                "06 12 34",
                "invalide",
                "12 rue des Lilas");
        assertEquals("Numéro de téléphone invalide (10 chiffres attendus)", result);
    }

    @Test
    public void isPhoneValid_edgeCases() {
        assertTrue(BuyerInfoValidator.isPhoneValid("0612345678"));
        assertTrue(BuyerInfoValidator.isPhoneValid("06 12 34 56 78"));
        assertFalse(BuyerInfoValidator.isPhoneValid("06 12 34"));
        assertFalse(BuyerInfoValidator.isPhoneValid("06 12 34 56 78 90"));
        assertFalse(BuyerInfoValidator.isPhoneValid("06 12 ab 56 78"));
        assertFalse(BuyerInfoValidator.isPhoneValid(null));
    }

    @Test
    public void isEmailValid_edgeCases() {
        assertTrue(BuyerInfoValidator.isEmailValid("marie.dupont@mail.fr"));
        assertTrue(BuyerInfoValidator.isEmailValid("a@b.c"));
        assertFalse(BuyerInfoValidator.isEmailValid("marie.dupont.mail.fr"));
        assertFalse(BuyerInfoValidator.isEmailValid("a@@b.fr"));
        assertFalse(BuyerInfoValidator.isEmailValid("@mail.fr"));
        assertFalse(BuyerInfoValidator.isEmailValid("marie@localhost"));
        assertFalse(BuyerInfoValidator.isEmailValid("marie@mail."));
        assertFalse(BuyerInfoValidator.isEmailValid("marie dupont@mail.fr"));
        assertFalse(BuyerInfoValidator.isEmailValid(null));
    }
}

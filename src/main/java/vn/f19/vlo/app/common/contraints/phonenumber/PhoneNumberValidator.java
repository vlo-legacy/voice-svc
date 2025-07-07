package vn.f19.vlo.app.common.contraints.phonenumber;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.apache.commons.lang3.StringUtils;

public class PhoneNumberValidator implements ConstraintValidator<PhoneNumberConstraint, String> {

    @Override
    public void initialize(PhoneNumberConstraint phoneNumber) {}

    @Override
    public boolean isValid(String phoneNumber, ConstraintValidatorContext cxt) {
        if (StringUtils.isBlank(phoneNumber)) {
            return false;
        }

        String regex1 = "^(03|05|07|08|09)[0-9]{8}$";
        String regex2 = "^(84)\\d{9}$";

        return phoneNumber.matches(regex1) || phoneNumber.matches(regex2);
    }
}

package com.marksandspencer.dataextract.helper;


import com.marksandspencer.dataextract.exception.InvalidStatusCodeException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;


@ExtendWith(MockitoExtension.class)
public class ProductStatusValidatorTest {

    private ProductStatusValidator productStatusValidator =  new ProductStatusValidator();


    @Test
    public void testValidateInvalidData() {

        String invalidStatus1 = "01,10,03";
        String invalidStatus2 = "11";

        InvalidStatusCodeException ex1 = Assertions.assertThrows(InvalidStatusCodeException.class, () -> {
            productStatusValidator.validateStatusCode(invalidStatus1);
        });
        InvalidStatusCodeException ex2 = Assertions.assertThrows(InvalidStatusCodeException.class, () -> {
            productStatusValidator.validateStatusCode(invalidStatus2);
        });
        Assertions.assertTrue(ex1.getMessage().contains("There are invalid status codes in the request, status: " + invalidStatus1));
        Assertions.assertTrue(ex2.getMessage().contains("There are invalid status codes in the request, status: " + invalidStatus2));

    }


}

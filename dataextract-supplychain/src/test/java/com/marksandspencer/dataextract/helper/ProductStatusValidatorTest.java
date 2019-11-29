package com.marksandspencer.dataextract.helper;


import com.marksandspencer.dataextract.exception.InvalidStatusCodeException;
import org.junit.Rule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.rules.ExpectedException;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


@ExtendWith(MockitoExtension.class)
public class ProductStatusValidatorTest {


    @Rule
    public ExpectedException expectedException = ExpectedException.none();

    @Mock
    private ProductStatusValidator productStatusValidator;


    @Test
    public void testValidateInvalidData() {

        String invalidStatus1 = "01,10,03";
        String invalidStatus2 = "11";

        expectedException.expect(InvalidStatusCodeException.class);
        expectedException.expectMessage("There are invalid status codes in the request, status: " + invalidStatus1);
        expectedException.expectMessage("There are invalid status codes in the request, status: " + invalidStatus2);

        productStatusValidator.validateStatusCode(invalidStatus1);
        productStatusValidator.validateStatusCode(invalidStatus2);

    }


}

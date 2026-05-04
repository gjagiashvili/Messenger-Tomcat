package com.messenger;

import org.junit.Assert;
import org.junit.Test;

public class MessageValidatorTest {

    @Test
    public void testValidMessage() {
        MessageValidator validator = MessageValidator.getInstance();
        

        Assert.assertTrue("true (correct message)", validator.isValid("გამარჯობა, როგორ ხარ?"));
        
        Assert.assertFalse("false (empty field)", validator.isValid(""));
        
        Assert.assertFalse("false (null)", validator.isValid(null));

        Assert.assertFalse("false (empty / space)", validator.isValid("   "));
    }
}
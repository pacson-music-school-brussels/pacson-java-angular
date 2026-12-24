package com.pacsonmusicschool.backend.common.exception;

import com.pacsonmusicschool.backend.common.exception.builder.ApiException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;

public class BadTokenException extends ApiException {
    public BadTokenException() {
        // TODO replace with BAD_TOKEN once pushed
        super(ErrorCode.BAD_CREDENTIAL, "This token has expired");
    }
}

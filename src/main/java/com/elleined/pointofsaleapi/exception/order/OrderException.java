package com.elleined.pointofsaleapi.exception.order;

import com.elleined.pointofsaleapi.exception.POSException;

public class OrderException extends POSException {
    public OrderException(String message) {
        super(message);
    }
}

package main.java.api.binance;

public enum ErrorCode {
    UNKNOWN(-1000, "An unknown error occurred while processing the request.", ErrorGroup.GENERAL_SERVER_OR_NETWORK_ISSUES),
    DISCONNECTED(-1001, "Internal error; unable to process your request. Please try again.", ErrorGroup.GENERAL_SERVER_OR_NETWORK_ISSUES),
    UNAUTHORIZED(-1002, "You are not authorized to execute this request.", ErrorGroup.GENERAL_SERVER_OR_NETWORK_ISSUES),
    TOO_MANY_REQUESTS(-1003, "Too many requests queued. Too much request weight used; current limit is %s request weight per %s. Please use WebSocket Streams for live updates to avoid polling the API. Way too much request weight used; IP banned until %s. Please use WebSocket Streams for live updates to avoid bans.", ErrorGroup.GENERAL_SERVER_OR_NETWORK_ISSUES),
    UNEXPECTED_RESP(-1006, "An unexpected response was received from the message bus. Execution status unknown.", ErrorGroup.GENERAL_SERVER_OR_NETWORK_ISSUES),
    TIMEOUT(-1007, "Timeout waiting for response from backend server. Send status unknown; execution status unknown.", ErrorGroup.GENERAL_SERVER_OR_NETWORK_ISSUES),
    SERVER_BUSY(-1008, "Server is currently overloaded with other requests. Please try again in a few minutes.", ErrorGroup.GENERAL_SERVER_OR_NETWORK_ISSUES),
    UNKNOWN_ORDER_COMPOSITION(-1014, "Unsupported order combination.", ErrorGroup.GENERAL_SERVER_OR_NETWORK_ISSUES),
    TOO_MANY_ORDERS(-1015, "Too many new orders. Too many new orders; current limit is %s orders per %s.", ErrorGroup.GENERAL_SERVER_OR_NETWORK_ISSUES),
    SERVICE_SHUTTING_DOWN(-1016, "This service is no longer available.", ErrorGroup.GENERAL_SERVER_OR_NETWORK_ISSUES),
    UNSUPPORTED_OPERATION(-1020, "This operation is not supported.", ErrorGroup.GENERAL_SERVER_OR_NETWORK_ISSUES),
    INVALID_TIMESTAMP(-1021, "Timestamp for this request is outside of the recvWindow. Timestamp for this request was 1000ms ahead of the server's time.", ErrorGroup.GENERAL_SERVER_OR_NETWORK_ISSUES),
    INVALID_SIGNATURE(-1022, "Signature for this request is not valid.", ErrorGroup.GENERAL_SERVER_OR_NETWORK_ISSUES),
    ILLEGAL_CHARS(-1100, "Illegal characters found in a parameter. Illegal characters found in parameter '%s'; legal range is '%s'.", ErrorGroup.REQUEST_ISSUES),
    TOO_MANY_PARAMETERS(-1101, "Too many parameters sent for this endpoint. Too many parameters; expected '%s' and received '%s'. Duplicate values for a parameter detected.", ErrorGroup.REQUEST_ISSUES),
    MANDATORY_PARAM_EMPTY_OR_MALFORMED(-1102, "A mandatory parameter was not sent, was empty/null, or malformed. Mandatory parameter '%s' was not sent, was empty/null, or malformed. Param '%s' or '%s' must be sent, but both were empty/null!", ErrorGroup.REQUEST_ISSUES),
    UNKNOWN_PARAM(-1103, "An unknown parameter was sent.", ErrorGroup.REQUEST_ISSUES),
    UNREAD_PARAMETERS(-1104, "Not all sent parameters were read. Not all sent parameters were read; read '%s' parameter(s) but was sent '%s'.", ErrorGroup.REQUEST_ISSUES),
    PARAM_EMPTY(-1105, "A parameter was empty. Parameter '%s' was empty.", ErrorGroup.REQUEST_ISSUES),
    PARAM_NOT_REQUIRED(-1106, "A parameter was sent when not required. Parameter '%s' sent when not required.", ErrorGroup.REQUEST_ISSUES),
    PARAM_OVERFLOW(-1108, "Parameter '%s' overflowed.", ErrorGroup.REQUEST_ISSUES),
    BAD_PRECISION(-1111, "Parameter '%s' has too much precision.", ErrorGroup.REQUEST_ISSUES),
    NO_DEPTH(-1112, "No orders on book for symbol.", ErrorGroup.REQUEST_ISSUES),
    TIF_NOT_REQUIRED(-1114, "TimeInForce parameter sent when not required.", ErrorGroup.REQUEST_ISSUES),
    INVALID_TIF(-1115, "Invalid timeInForce.", ErrorGroup.REQUEST_ISSUES),
    INVALID_ORDER_TYPE(-1116, "Invalid orderType.", ErrorGroup.REQUEST_ISSUES),
    INVALID_SIDE(-1117, "Invalid side.", ErrorGroup.REQUEST_ISSUES),
    EMPTY_NEW_CL_ORD_ID(-1118, "New client order ID was empty.", ErrorGroup.REQUEST_ISSUES),
    EMPTY_ORG_CL_ORD_ID(-1119, "Original client order ID was empty.", ErrorGroup.REQUEST_ISSUES),
    BAD_INTERVAL(-1120, "Invalid interval.", ErrorGroup.REQUEST_ISSUES),
    BAD_SYMBOL(-1121, "Invalid symbol.", ErrorGroup.REQUEST_ISSUES),
    INVALID_LISTEN_KEY(-1125, "This listenKey does not exist.", ErrorGroup.REQUEST_ISSUES),
    MORE_THAN_XX_HOURS(-1127, "Lookup interval is too big. More than %s hours between startTime and endTime.", ErrorGroup.REQUEST_ISSUES),
    OPTIONAL_PARAMS_BAD_COMBO(-1128, "Combination of optional parameters invalid.", ErrorGroup.REQUEST_ISSUES),
    INVALID_PARAMETER(-1130, "Invalid data sent for a parameter. Data sent for parameter '%s' is not valid.", ErrorGroup.REQUEST_ISSUES),
    BAD_STRATEGY_TYPE(-1134, "strategyType was less than 1000000.", ErrorGroup.REQUEST_ISSUES),
    INVALID_JSON(-1135, "Invalid JSON Request. JSON sent for parameter '%s' is not valid.", ErrorGroup.REQUEST_ISSUES),
    INVALID_TICKER_TYPE(-1139, "Invalid ticker type.", ErrorGroup.REQUEST_ISSUES),
    INVALID_CANCEL_RESTRICTIONS(-1145, "cancelRestrictions has to be either ONLY_NEW or ONLY_PARTIALLY_FILLED.", ErrorGroup.REQUEST_ISSUES),
    DUPLICATE_SYMBOLS(-1151, "Symbol is present multiple times in the list.", ErrorGroup.REQUEST_ISSUES),
    INVALID_SBE_HEADER(-1152, "Invalid X-MBX-SBE header; expected <SCHEMA_ID>:<VERSION>.", ErrorGroup.REQUEST_ISSUES),
    UNSUPPORTED_SCHEMA_ID(-1153, "Unsupported SBE schema ID or version specified in the X-MBX-SBE header.", ErrorGroup.REQUEST_ISSUES),
    SBE_DISABLED(-1155, "SBE is not enabled.", ErrorGroup.REQUEST_ISSUES),
    OCO_ORDER_TYPE_REJECTED(-1158, "Order type not supported in OCO. If the order type provided in the aboveType and/or belowType is not supported.", ErrorGroup.REQUEST_ISSUES),
    OCO_ICEBERGQTY_TIMEINFORCE(-1160, "Parameter '%s' is not supported if aboveTimeInForce/belowTimeInForce is not GTC. If the order type for the above or below leg is STOP_LOSS_LIMIT, and icebergQty is provided for that leg, the timeInForce has to be GTC else it will throw an error.", ErrorGroup.REQUEST_ISSUES),
    NEW_ORDER_REJECTED(-2010, "NEW_ORDER_REJECTED", ErrorGroup.REQUEST_ISSUES),
    CANCEL_REJECTED(-2011, "CANCEL_REJECTED", ErrorGroup.REQUEST_ISSUES),
    NO_SUCH_ORDER(-2013, "Order does not exist.", ErrorGroup.REQUEST_ISSUES),
    BAD_API_KEY_FMT(-2014, "API-key format invalid.", ErrorGroup.REQUEST_ISSUES),
    REJECTED_MBX_KEY(-2015, "Invalid API-key, IP, or permissions for action.", ErrorGroup.REQUEST_ISSUES),
    NO_TRADING_WINDOW(-2016, "No trading window could be found for the symbol. Try ticker/24hrs instead.", ErrorGroup.REQUEST_ISSUES),
    ORDER_ARCHIVED(-2026, "Order was canceled or expired with no executed qty over 90 days ago and has been archived.", ErrorGroup.REQUEST_ISSUES);

    private final int code;
    private final String description;
    private final ErrorGroup group;

    ErrorCode(int code, String description, ErrorGroup group) {
        this.code = code;
        this.description = description;
        this.group = group;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public ErrorGroup getGroup() {
        return group;
    }
    
 // Статический метод для получения сообщения по коду
    public static String getDescriptionByCode(int code) {
        for (ErrorCode errorCode : ErrorCode.values()) {
            if (errorCode.getCode() == code) {
                return errorCode.getDescription();
            }
        }
        return "Error code not found."; // Возвращаемое значение по умолчанию, если код не найден
    }

}



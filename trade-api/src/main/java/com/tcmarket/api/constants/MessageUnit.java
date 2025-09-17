package com.tcmarket.api.constants;

import java.util.StringTokenizer;

public class MessageUnit {
    //contants type
    public static final String NOTIFY_HAZELCAST = "NOTIFY_HAZELCAST";
    public static final String ALL = "ALL";

    public static final String LEVERAGE_CODE_DEFAULT = "1:100";
    public static final String ACCOUNT_REQUEST_DEFAULT = "0";
    public static final String TRANSACTION_HISTORY_SUCCESS = "0";
    public static final String SUBJECT_OTP = "OTP Verification";
    public static final String TEXT_OTP = "Your OTP: ";
    public static final String SUBJECT_REJECT_EKYC = "[TCMARKET.CO] EKYC bị từ chối";
    public static final String TEXT_REJECT_EKYC = "Thông tin của bạn bị từ chối vì lý do: ";
    public static final String CHANGE_PASSWORD = "CHANGE";
    public static final String FORGOT_PASSWORD = "FORGOT";
    //Message
    public static final String CODE_SUCCESS = "00";
    public static final String MESSAGE_VI_SUCCESS = "Thành công";
    public static final String MESSAGE_EN_SUCCESS = "Success";
    public static final String FORMAT_WRONG = "01";
    public static final String MESSAGE_VI_FORMAT_WRONG = "Sai định dạng";
    public static final String MESSAGE_EN_FORMAT_WRONG = "Wrong format";
    public static final String REQUIRED_FIELDS = "02";
    public static final String MESSAGE_VI_REQUIRED_FIELDS = "Trường bắt buộc";
    public static final String MESSAGE_EN_REQUIRED_FIELDS = "Required fields";
    public static final String NO_MATCHING_FIELDS = "03";
    public static final String MESSAGE_VI_NO_MATCHING_FIELDS = " Mật khẩu không trùng khớp";
    public static final String MESSAGE_EN_NO_MATCHING_FIELDS = "Password do not match.";

    public static final String USER_EXITS = "04";
    public static final String MESSAGE_VI_USER_EXITS = "Địa chỉ email không hợp lệ hoặc tài khoản đã tồn tại...";
    public static final String MESSAGE_EN_USER_EXITS = "Invalid email address or an account already exists...";
    public static final String INTERNAL_ERROR_SERVER = "500";
    public static final String MESSAGE_VI_INTERNAL_ERROR_SERVER = "Hệ thống đang bị gián đoạn, Quý khách vui lòng thử lại sau...";
    public static final String MESSAGE_EN_INTERNAL_ERROR_SERVER = "System has been interrupted,Please try again later...";

    public static final String OTP_EXPIRED = "05";
    public static final String MESSAGE_VI_OTP_EXPIRED = "OTP hết hạn. Vui lòng gửi lại...";
    public static final String MESSAGE_EN_OTP_EXPIRED = "OTP has expired. Please send again...";
    public static final String USER_VERIFY = "06";
    public static final String MESSAGE_VI_USER_VERIFY = "Tài khoản chưa được xác thực...";
    public static final String MESSAGE_EN_USER_VERIFY = "Account don't verify...";
    public static final String TOKEN_EXPIRED = "401";
    public static final String MESSAGE_VI_TOKEN_EXPIRED = "Token hết hạn. Vui lòng gửi lại...";
    public static final String MESSAGE_EN_TOKEN_EXPIRED = "Token has expired. Please send again...";
    public static final String USER_FORGOT = "07";
    public static final String MESSAGE_VI_USER_FORGOT = "Địa chỉ email không tồn tại trên hệ thống...";
    public static final String MESSAGE_EN_USER_FORGOT = "Email address don't exists...";

    public static final String NO_DATA = "08";
    public static final String MESSAGE_VI_NO_DATA = "Không có dữ liệu...";
    public static final String MESSAGE_EN_NO_DATA = "No data...";

    public static final String NOT_FOUND_LEVERAGE_ID = "09";
    public static final String MESSAGE_VI_NOT_FOUND_LEVERAGE_ID = "Mã đòn bảy không tồn tại...";
    public static final String MESSAGE_EN_NOT_FOUND_LEVERAGE_ID = "Leverage code is not exists...";

    public static final String GROUP_NO_EXITS = "10";
    public static final String MESSAGE_VI_GROUP_NO_EXITS = "Nhóm này không tồn tại...";
    public static final String MESSAGE_EN_GROUP_NO_EXITS = "Group is not exists...";
    public static final String NOT_FOUND_ACCT_TRAN_ID = "11";
    public static final String MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID = "Tài khoản giao dịch không tồn tại...";
    public static final String MESSAGE_EN_NOT_FOUND_ACCT_TRAN_ID = "Account Transaction is not exists...";

    public static final String GROUP_EXITS = "10";
    public static final String MESSAGE_VI_GROUP_EXITS = "Nhóm này không tồn tại...";
    public static final String MESSAGE_EN_GROUP_EXITS = "Group is not exists...";

    public static final String SYMBOL_NOT_EXITS = "11";
    public static final String MESSAGE_VI_SYMBOL_NOT_EXITS = "Mã này không tồn tại...";
    public static final String MESSAGE_EN_SYMBOL_NOT_EXITS = "Symbol is not exists...";
    public static final String INVALID_REQUEST_IB = "12";
    public static final String MESSAGE_VI_INVALID_REQUEST_IB = "Tài khoản đã gửi yêu cầu trở thành ib...";
    public static final String MESSAGE_EN_INVALID_REQUEST_IB = "Account that submitted the request to become an ib....";

    public static final String NO_ENOUGH_BALANCE_ACCOUNT_TRANSACTION = "13";
    public static final String MESSAGE_VI_NO_ENOUGH_BALANCE_ACCOUNT_TRANSACTION = "Số dư trong tài khoản không đủ ...";
    public static final String MESSAGE_EN_NO_ENOUGH_BALANCE_ACCOUNT_TRANSACTION = "The account balance is not enough...";
    public static final String ZERO_THAN_GREATER_BALANCE_ACCOUNT_TRANSACTION = "14";
    public static final String MESSAGE_VI_ZERO_THAN_GREATER_BALANCE_ACCOUNT_TRANSACTION = "Số dư trong tài khoản lớn hơn 0 ...";
    public static final String MESSAGE_EN_ZERO_THAN_GREATER_BALANCE_ACCOUNT_TRANSACTION = "The account balance is greater than 0...";
    public static final String IDENTIFY_EKYC_ACCOUNT = "15";
    public static final String MESSAGE_VI_IDENTIFY_EKYC_ACCOUNT = "Tài khoản cần định danh EKYC ...";
    public static final String MESSAGE_EN_IDENTIFY_EKYC_ACCOUNT = "The account must to identifiers EKYC ...";

    public static final String MESSAGE_VI_NOT_FOUNT_BANK_ACCOUNT = "Không tồn tại tài khoản bankAccountID này";

    public static final String INVALID_REQUEST_MASTER = "16";
    public static final String MESSAGE_VI_INVALID_REQUEST_MASTER = "Tài khoản đã gửi yêu cầu trở thành master...";
    public static final String MESSAGE_EN_INVALID_REQUEST_MASTER = "Account that submitted the request to become a master....";
    public static final String ACCOUNT_WAS_MASTER = "16";
    public static final String MESSAGE_VI_ACCOUNT_WAS_MASTER = "Tài khoản đã trở thành master...";
    public static final String MESSAGE_EN_ACCOUNT_WAS_MASTER = "Account was to become a master....";
    public static final String TYPE_SUCCESS_REQUEST_IB = "SUCCESS";
    public static final String TYPE_INIT_REQUEST_IB = "INIT";
    public static final String OTP_WRONG = "17";
    public static final String MESSAGE_VI_OTP_WRONG = "Nhập sai OTP. Vui lòng nhập lại...";
    public static final String MESSAGE_EN_OTP_WRONG = "OTP wrong. Please typing again...";

    public static final String PAYMENT_DEPOSIT_VI = "Nạp tiền";
    public static final String PAYMENT_DEPOSIT_EN = "Top up";
    public static final String PAYMENT_WITHDRAW_VI = "Rút tiền";
    public static final String PAYMENT_WITHDRAW_EN = "Withdraw fund";
    public static final String FORMAT_DATE = "MM/dd/yyyy HH:mm:ss";

    public static final String LOCK_ACCOUNT = "18";
    public static final String MESSAGE_VI_LOCK_ACCOUNT = "Tài khoản của bạn đang bị khóa. Vui lòng liên hệ đến quản trị hệ thống...";
    public static final String MESSAGE_EN_LOCK_ACCOUNT = "Your account is locked. Please contact system administrator...";

    public static final String USER_NO_EXITS = "10";
    public static final String MESSAGE_EN_USER_NO_EXITS = "User is not exists...";
    public static final String MESSAGE_VI_USER_NO_EXITS = "Người dùng không tồn tại...";

    public static final String CANCEL_ACCOUNT_MASTER = "19";
    public static final String MESSAGE_VI_CANCEL_ACCOUNT_MASTER = "Từ chối tài khoản trở thành master...";
    public static final String MESSAGE_EN_CANCEL_ACCOUNT_MASTER = "Refuse account to become master....";
    public static final String ACCOUNT_WAS_IB = "20";
    public static final String MESSAGE_VI_ACCOUNT_WAS_IB = "Tài khoản đã trở thành IB...";
    public static final String MESSAGE_EN_ACCOUNT_WAS_IB = "Account was to become a IB....";
    public static final String ID_NOT_EXITS = "21";
    public static final String MESSAGE_VI_ID_NOT_EXITS = "Id này không tồn tại...";
    public static final String MESSAGE_EN_ID_NOT_EXITS = "Id is not exists...";
    public static final String IB_LINK_EXITS = "22";
    public static final String MESSAGE_VI_IB_LINK_EXITS = "Đã có người dùng khác sử dụng link đăng ký này...";
    public static final String MESSAGE_EN_IB_LINK_EXITS = "There are other users using this registration link!...";

    public static final String USER_EXITS_NO_VERIFY = "23";
    public static final String MESSAGE_VI_USER_EXITS_NO_VERIFY = "Địa chỉ email đã tồn tại.Vui lòng đăng nhập ...";
    public static final String MESSAGE_EN_USER_EXITS_NO_VERIFY = "Invalid email address or an account already exists...";

    public static final String USER_EXITS_WRONG_PASS = "24";
    public static final String MESSAGE_VI_USER_EXITS_WRONG_PASS = "Mật khẩu không chính xác, xin vui lòng nhập lại....";
    public static final String MESSAGE_EN_USER_EXITS_WRONG_PASS = "Your password is not correct, please enter again...";

    public static final String USER_NO_REGISTER = "25";
    public static final String MESSAGE_VI_USER_NO_REGISTER = "Tài khoản của quý khách chưa đăng ký, vui lòng đăng ký....";
    public static final String MESSAGE_EN_USER_NO_REGISTER = " Email is not registered, please register again...";

    public static final String  INVALID_SPREAD= "26";
    public static final String MESSAGE_VI_INVALID_SPREAD = "Giá trị Spread Min phải bé hơn Spread max....";
    public static final String MESSAGE_EN_INVALID_SPREAD = "Spread Min value must be less than Spread max...";
    public static final String  INVALID_GROUP= "28";
    public static final String MESSAGE_VI_INVALID_GROUP = "Group của tài khoản không thuộc Group Live....";
    public static final String MESSAGE_EN_INVALID_GROUP = "The account's group is not part of Group Live...";


    public static final String TYPE_OPEN_TRADE = "OPEN";
    public static final String TYPE_ACTIVE_TRADE = "ACTIVE";
    public static final String TYPE_CLOSE_TRADE = "CLOSE";


    public static final String FIELD_GROUPS_JSON = "groups";
    public static final String FIELD_GROUP_JSON = "group";
    public static final String FIELD_LIST_SYMBOL_JSON = "listSymbol";
    public static final String FIELD_SPREAD_MIN_JSON = "spreadMin";
    public static final String FIELD_SPREAD_MAX_JSON = "spreadMax";
    public static final String FIELD_EXCHANGE_JSON = "exchange";
    public static final String FIELD_SYMBOL_JSON = "symbol";
    public static final String FIELD_BID_JSON = "bid";
    public static final String FIELD_ID_JSON = "id";
    public static final String FIELD_SYMBOL_FAVOURITE_JSON = "isSymbolFavourite";

    public static final String FIELD_ASK_JSON = "ask";
    public static final String FIELD_SPREAD_JSON = "spread";
    public static final String FIELD_SYMBOL_CODE_JSON = "symbol";

    public static final String FIELD_CHP_JSON = "chp";

    public static final String  INVALID_LINK_IB= "27";
    public static final String MESSAGE_VI_INVALID_LINK_IB = "Link giới thiệu không tồn tại...";
    public static final String MESSAGE_EN_INVALID_LINK_IB = " Referral link does not exist....";
    public static final String NULL_STRING = "null";
    public static final String JSON_NULL_ARRAY = "[]";
    public static final String TOTAL_BALANCE = "TotalBalance";
    public static final String BANK_MSB_VA_DO_AUTH = "doAuth";
    public static final String BANK_MSB_VA_CREATE_VA = "createVA";

    public static final String  CREATE_VA_SUCCESS = "0";
    public static final String MESSAGE_VI_CREATE_VA_SUCCESS = "Tạo tài khoản thành công...";
    public static final String MESSAGE_EN_CREATE_VA_SUCCESS = "Creating the account successfully...";
    public static final String  ACCOUNT_VA_EXITS = "206";
    public static final String MESSAGE_VI_ACCOUNT_VA_EXITS = "Tài khoản VA đã tồn tại...";
    public static final String MESSAGE_EN_ACCOUNT_VA_EXITS = "Account VA exists...";
    public static final String FORMAT_DATE_SECOND = "dd/MM/yyyy hh:mm:ss.SSS";
    public static final String GEN_QR_FORMAT = "text";
    public static final String GEN_QR_TEMPLATE = "compact";

    public static final String FIELD_TRANS_ID = "transId";
    public static final String FIELD_TRANSACTION_ACCOUNT = "transactionAccount";
    public static final String FIELD_PREFERENTIAL_FEE = "preferentialFee";
    public static final String FIELD_AVERAGE_PROFIT_DAY = "avgProfitDay";
    public static final String FIELD_AVERAGE_POSITIVE_PROFIT = "avgPositiveProfit";
    public static final String FIELD_AVERAGE_NEGATIVE_PROFIT = "avgNegativeProfit";
    public static final String FIELD_AVERAGE_BALANCE = "averageBalance";
    public static final String FIELD_PERCENT = "percent";

    public static final String FIELD_PROFIT_DAY = "profitDay";
    public static final String FIELD_PROFIT_MONTH = "profitMonth";
    public static final String FIELD_TCMARKET = "TCMARKET";
    public static final String TOTAL_BALANCE_REDIS = "TOTAL_BALANCE";
    public static final String REGEX_JSON = "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}";
    public static final String MESSAGE_VI_VALIDATE_SPREAD = "Giá trị spread phải là số nguyên dương";
    public static final String MESSAGE_EN_VALIDATE_SPREAD = "The spread value must be a positive integer";
}

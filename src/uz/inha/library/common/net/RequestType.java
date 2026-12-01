package uz.inha.library.common.net;

/** Client serverga yuborishi mumkin bo'lgan so'rov turlari. */
public enum RequestType {
    LOGIN,
    GET_STATS,

    GET_BOOKS,
    SEARCH_BOOKS,
    ADD_BOOK,
    UPDATE_BOOK,
    DELETE_BOOK,

    GET_MEMBERS,
    ADD_MEMBER,
    UPDATE_MEMBER,
    DELETE_MEMBER,

    GET_LOANS,
    ISSUE_BOOK,
    RETURN_BOOK
}

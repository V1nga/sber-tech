package ru.sbertech.library.entity;

/** Роль пользователя для Spring Security: ADMIN видит книги всех, USER - только свои. */
public enum Role {
    USER,
    ADMIN
}

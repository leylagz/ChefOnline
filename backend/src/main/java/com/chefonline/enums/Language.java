package com.chefonline.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Language {

    AZ("Azerbaijani"),
    EN("English"),
    TR("Turkish"),
    RU("Russian");

    private final String displayName;
}
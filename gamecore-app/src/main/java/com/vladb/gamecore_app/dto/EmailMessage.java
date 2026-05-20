package com.vladb.gamecore_app.dto;

import java.io.Serializable;
import java.util.List;

public record EmailMessage(
        String toEmail,
        String userName,
        List<GameKeyInfo> keys,
        String type
) implements Serializable {}
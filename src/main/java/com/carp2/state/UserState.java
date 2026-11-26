package com.carp2.state;

import com.carp2.flows.FlowIds;

public record UserState(String stepId, UserContext context) {
    public static UserState idle() {
        return new UserState(FlowIds.IDLE, UserContext.empty());
    }
}
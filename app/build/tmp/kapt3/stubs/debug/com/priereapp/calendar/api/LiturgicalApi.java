package com.priereapp.calendar.api;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\b\u0002\bf\u0018\u00002\u00020\u0001J,\u0010\u0002\u001a\u00020\u00032\b\b\u0001\u0010\u0004\u001a\u00020\u00052\b\b\u0001\u0010\u0006\u001a\u00020\u00052\b\b\u0001\u0010\u0007\u001a\u00020\u0005H\u00a7@\u00a2\u0006\u0002\u0010\bJ(\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00030\n2\b\b\u0001\u0010\u0004\u001a\u00020\u00052\b\b\u0001\u0010\u0006\u001a\u00020\u0005H\u00a7@\u00a2\u0006\u0002\u0010\u000b\u00a8\u0006\f"}, d2 = {"Lcom/priereapp/calendar/api/LiturgicalApi;", "", "getDayDetails", "Lcom/priereapp/calendar/api/LiturgicalDayResponse;", "year", "", "month", "day", "(IIILkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getMonthCalendar", "", "(IILkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public abstract interface LiturgicalApi {
    
    @retrofit2.http.GET(value = "api/v0/fr/calendars/default/{year}/{month}")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getMonthCalendar(@retrofit2.http.Path(value = "year")
    int year, @retrofit2.http.Path(value = "month")
    int month, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<com.priereapp.calendar.api.LiturgicalDayResponse>> $completion);
    
    @retrofit2.http.GET(value = "api/v0/fr/calendars/default/{year}/{month}/{day}")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getDayDetails(@retrofit2.http.Path(value = "year")
    int year, @retrofit2.http.Path(value = "month")
    int month, @retrofit2.http.Path(value = "day")
    int day, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.priereapp.calendar.api.LiturgicalDayResponse> $completion);
}
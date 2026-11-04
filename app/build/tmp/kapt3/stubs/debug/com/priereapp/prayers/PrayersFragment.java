package com.priereapp.prayers;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0017\u001a\u00020\u00062\u0006\u0010\u0018\u001a\u00020\u0019H\u0002J\b\u0010\u001a\u001a\u00020\u0006H\u0002J\u0010\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u001eH\u0002J$\u0010\u001f\u001a\u00020\u00062\u0006\u0010 \u001a\u00020!2\b\u0010\"\u001a\u0004\u0018\u00010#2\b\u0010$\u001a\u0004\u0018\u00010%H\u0016J\u0006\u0010&\u001a\u00020\u001cR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R(\u0010\f\u001a\u00020\u000b*\u00020\u00062\u0006\u0010\n\u001a\u00020\u000b8B@BX\u0082\u000e\u00a2\u0006\f\u001a\u0004\b\r\u0010\u000e\"\u0004\b\u000f\u0010\u0010R(\u0010\u0011\u001a\u00020\u000b*\u00020\u00122\u0006\u0010\n\u001a\u00020\u000b8B@BX\u0082\u000e\u00a2\u0006\f\u001a\u0004\b\u0013\u0010\u0014\"\u0004\b\u0015\u0010\u0016\u00a8\u0006\'"}, d2 = {"Lcom/priereapp/prayers/PrayersFragment;", "Landroidx/fragment/app/Fragment;", "()V", "prayersContainer", "Landroid/widget/LinearLayout;", "searchBarView", "Landroid/view/View;", "searchEditText", "Landroid/widget/EditText;", "staticContent", "value", "", "backgroundColor", "getBackgroundColor", "(Landroid/view/View;)I", "setBackgroundColor", "(Landroid/view/View;I)V", "textStyle", "Landroid/widget/TextView;", "getTextStyle", "(Landroid/widget/TextView;)I", "setTextStyle", "(Landroid/widget/TextView;I)V", "createPrayerCard", "prayer", "Lcom/priereapp/prayers/Prayer;", "createVerseCard", "filterPrayers", "", "query", "", "onCreateView", "inflater", "Landroid/view/LayoutInflater;", "container", "Landroid/view/ViewGroup;", "savedInstanceState", "Landroid/os/Bundle;", "toggleSearch", "app_debug"})
public final class PrayersFragment extends androidx.fragment.app.Fragment {
    private android.widget.LinearLayout prayersContainer;
    private android.widget.EditText searchEditText;
    private android.widget.LinearLayout staticContent;
    @org.jetbrains.annotations.Nullable()
    private android.view.View searchBarView;
    
    public PrayersFragment() {
        super();
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public android.view.View onCreateView(@org.jetbrains.annotations.NotNull()
    android.view.LayoutInflater inflater, @org.jetbrains.annotations.Nullable()
    android.view.ViewGroup container, @org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
        return null;
    }
    
    public final void toggleSearch() {
    }
    
    private final void filterPrayers(java.lang.String query) {
    }
    
    private final android.view.View createVerseCard() {
        return null;
    }
    
    private final android.view.View createPrayerCard(com.priereapp.prayers.Prayer prayer) {
        return null;
    }
    
    private final int getBackgroundColor(android.view.View $this$backgroundColor) {
        return 0;
    }
    
    private final void setBackgroundColor(android.view.View $this$backgroundColor, int value) {
    }
    
    private final int getTextStyle(android.widget.TextView $this$textStyle) {
        return 0;
    }
    
    private final void setTextStyle(android.widget.TextView $this$textStyle, int value) {
    }
}
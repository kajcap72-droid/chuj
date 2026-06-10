package pl.net.abakus.eremiza.framework;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/* JADX INFO: loaded from: classes2.dex */
public class InsetManager {

    public enum InsetUsage {
        IGNORE,
        PADDING,
        MARGIN
    }

    public static void handleInsets(View view, InsetUsage insetUsage, InsetUsage insetUsage2, InsetUsage insetUsage3, InsetUsage insetUsage4) {
        handleInsets(view, insetUsage, insetUsage2, insetUsage3, insetUsage4, false, true);
    }

    public static void handleInsets(View view, InsetUsage insetUsage, InsetUsage insetUsage2, InsetUsage insetUsage3, InsetUsage insetUsage4, boolean z) {
        handleInsets(view, insetUsage, insetUsage2, insetUsage3, insetUsage4, z, true);
    }

    public static void handleInsets(View view, final InsetUsage insetUsage, final InsetUsage insetUsage2, final InsetUsage insetUsage3, final InsetUsage insetUsage4, final boolean z, final boolean z2) {
        if (view == null) {
            return;
        }
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        final Rect rect = new Rect(marginLayoutParams != null ? marginLayoutParams.leftMargin : 0, marginLayoutParams != null ? marginLayoutParams.topMargin : 0, marginLayoutParams != null ? marginLayoutParams.rightMargin : 0, marginLayoutParams != null ? marginLayoutParams.bottomMargin : 0);
        final Rect rect2 = new Rect(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), view.getPaddingBottom());
        ViewCompat.setOnApplyWindowInsetsListener(view, new OnApplyWindowInsetsListener() { // from class: pl.net.abakus.eremiza.framework.InsetManager$$ExternalSyntheticLambda0
            @Override // androidx.core.view.OnApplyWindowInsetsListener
            public final WindowInsetsCompat onApplyWindowInsets(View view2, WindowInsetsCompat windowInsetsCompat) {
                return InsetManager.lambda$handleInsets$0(z, z2, insetUsage, insetUsage2, insetUsage3, insetUsage4, rect2, rect, view2, windowInsetsCompat);
            }
        });
    }

    static /* synthetic */ WindowInsetsCompat lambda$handleInsets$0(boolean z, boolean z2, InsetUsage insetUsage, InsetUsage insetUsage2, InsetUsage insetUsage3, InsetUsage insetUsage4, Rect rect, Rect rect2, View view, WindowInsetsCompat windowInsetsCompat) {
        int iSystemBars = WindowInsetsCompat.Type.systemBars();
        if (z) {
            iSystemBars |= WindowInsetsCompat.Type.displayCutout();
        }
        if (z2) {
            iSystemBars |= WindowInsetsCompat.Type.ime();
        }
        Insets insets = windowInsetsCompat.getInsets(iSystemBars);
        Rect rect3 = new Rect(insetUsage == InsetUsage.PADDING ? insets.left : 0, insetUsage2 == InsetUsage.PADDING ? insets.top : 0, insetUsage3 == InsetUsage.PADDING ? insets.right : 0, insetUsage4 == InsetUsage.PADDING ? insets.bottom : 0);
        view.setPadding(rect.left + rect3.left, rect.top + rect3.top, rect.right + rect3.right, rect.bottom + rect3.bottom);
        Rect rect4 = new Rect(insetUsage == InsetUsage.MARGIN ? insets.left : 0, insetUsage2 == InsetUsage.MARGIN ? insets.top : 0, insetUsage3 == InsetUsage.MARGIN ? insets.right : 0, insetUsage4 == InsetUsage.MARGIN ? insets.bottom : 0);
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        if (marginLayoutParams != null) {
            marginLayoutParams.leftMargin = rect2.left + rect4.left;
            marginLayoutParams.topMargin = rect2.top + rect4.top;
            marginLayoutParams.rightMargin = rect2.right + rect4.right;
            marginLayoutParams.bottomMargin = rect2.bottom + rect4.bottom;
            view.setLayoutParams(marginLayoutParams);
        }
        return WindowInsetsCompat.CONSUMED;
    }
}

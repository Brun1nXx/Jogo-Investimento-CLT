package br.com.rico.clt.ui;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.Button;

import br.com.rico.clt.R;

/** Navegação leve entre as cinco áreas, sem depender do TabHost deprecated. */
public final class GameTabs {
    private final Activity activity;
    private final Button[] buttons;
    private final View[] contents;

    public GameTabs(Activity activity) {
        this.activity = activity;
        int[] buttonIds = {R.id.tabButtonHome, R.id.tabButtonRoutine, R.id.tabButtonMarket,
                R.id.tabButtonGoals, R.id.tabButtonProfile};
        int[] contentIds = {R.id.tab_home, R.id.tab_routine, R.id.tab_market,
                R.id.tab_goals, R.id.tab_profile};
        buttons = new Button[buttonIds.length];
        contents = new View[contentIds.length];
        for (int i = 0; i < buttons.length; i++) {
            final int index = i;
            buttons[i] = activity.findViewById(buttonIds[i]);
            contents[i] = activity.findViewById(contentIds[i]);
            buttons[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    show(index);
                }
            });
        }
        show(0);
    }

    public void show(int index) {
        if (index < 0 || index >= buttons.length) {
            return;
        }
        for (int i = 0; i < buttons.length; i++) {
            boolean selected = i == index;
            contents[i].setVisibility(selected ? View.VISIBLE : View.GONE);
            buttons[i].setSelected(selected);
            buttons[i].setBackgroundResource(selected ? R.drawable.bg_primary : R.drawable.bg_secondary);
            int color = activity.getResources().getColor(selected ? R.color.on_primary : R.color.text);
            buttons[i].setTextColor(color);
            tintIcon(buttons[i], color);
        }
    }

    private void tintIcon(Button button, int color) {
        Drawable[] drawables = button.getCompoundDrawables();
        if (drawables.length > 2 && drawables[2] != null) {
            Drawable icon = drawables[2].mutate();
            icon.setTint(color);
            button.setCompoundDrawablesWithIntrinsicBounds(
                    drawables[0], drawables[1], icon, drawables[3]);
        }
    }
}

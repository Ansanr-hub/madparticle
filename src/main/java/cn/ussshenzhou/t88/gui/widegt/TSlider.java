package cn.ussshenzhou.t88.gui.widegt;

import cn.ussshenzhou.t88.gui.screen.TScreen;
import cn.ussshenzhou.t88.gui.util.MouseHelper;
import cn.ussshenzhou.t88.gui.util.VanillaWidget2TComponentHelper;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.joml.Vector2i;

import javax.annotation.Nullable;
import java.util.LinkedList;
import java.util.function.BiFunction;
import java.util.function.Consumer;

/** Fabric 26.2 版滑块：基于 AbstractSliderButton。 */
public class TSlider extends AbstractSliderButton implements TWidget, TResponder<Double> {
    protected boolean visible = true;
    TComponent parent = null;
    TScreen parentScreen = null;
    double min, max;
    protected final LinkedList<Consumer<Double>> responders = new LinkedList<>();
    private final BiFunction<Component, Double, Component> label;

    @Deprecated
    public TSlider(double minValue, double maxValue, float pSteps, Component tipText) {
        this(tipText.getString(), minValue, maxValue, false, null, true);
    }

    public TSlider(String title, double minValue, double maxValue) {
        this(title, minValue, maxValue, true, null, true);
    }

    public TSlider(String title, double minValue, double maxValue, boolean showValueInTitle,
                   @Nullable Component tipText, boolean applyValueImmediately) {
        this(title, minValue, maxValue,
                (caption, value) -> showValueInTitle
                        ? Component.literal(caption.getString() + " " + String.format("%.2f", value))
                        : caption,
                tipText, applyValueImmediately);
    }

    public TSlider(String title, double minValue, double maxValue,
                   BiFunction<Component, Double, Component> textFromCaptionAndValue,
                   @Nullable Component tipText, boolean applyValueImmediately) {
        super(0, 0, 0, 20, Component.literal(title), 1.0);
        this.min = minValue;
        this.max = maxValue;
        this.label = textFromCaptionAndValue;
        setTooltip(tipText == null ? null : net.minecraft.client.gui.components.Tooltip.create(tipText));
        updateMessage();
    }

    public double relToAbsValueLinear(double relativeValue) {
        return relativeValue * (max - min) + min;
    }

    public double absToRelValueLinear(double absoluteValue) {
        return (absoluteValue - min) / (max - min);
    }

    @Deprecated
    @Override
    public void setValue(double value) {
        this.value = Mth.clamp(value, 0, 1);
        applyValue();
    }

    public void setRelValue(double relativeValue) {
        this.value = Mth.clamp(relativeValue, 0, 1);
        applyValue();
    }

    public void setAbsValue(double absoluteValue) {
        setRelValue(absToRelValueLinear(absoluteValue));
    }

    @Deprecated
    public void setValueWithoutRespond(double value) {
        this.value = Mth.clamp(value, 0, 1);
        applyValue(false);
    }

    public void setRelValueWithoutRespond(double relativeValue) {
        this.value = Mth.clamp(relativeValue, 0, 1);
        applyValue(false);
    }

    public void setAbsValueWithoutRespond(double absoluteValue) {
        this.value = absToRelValueLinear(absoluteValue);
        applyValue(false);
    }

    @Deprecated
    public double getValue() {
        return getAbsValue();
    }

    public double getRelValue() {
        return value;
    }

    public double getAbsValue() {
        return relToAbsValueLinear(value);
    }

    @Override
    protected void applyValue() {
        applyValue(true);
    }

    protected void applyValue(boolean respond) {
        if (respond) {
            respond(getAbsValue());
        }
        updateMessage();
    }

    @Override
    protected void updateMessage() {
        setMessage(label.apply(Component.literal(getMessage().getString()), getAbsValue()));
    }

    @Deprecated
    public void addValue(double delta) {
        setAbsValue(getAbsValue() + delta);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (isInRange(event, 2, 2)) {
            return super.mouseDragged(event, dx, dy);
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (isInRange(MouseHelper.getMouseX(), MouseHelper.getMouseY(), 2, 2)) {
            return super.keyPressed(event);
        }
        return false;
    }

    @Override
    public boolean isVisibleT() {
        return visible;
    }

    @Override
    public void setVisibleT(boolean visible) {
        this.visible = visible;
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        VanillaWidget2TComponentHelper.setBounds(x, y, width, height, this);
    }

    @Override
    public void setAbsBounds(int x, int y, int width, int height) {
        this.setX(x);
        this.setY(y);
        this.setWidth(width);
        this.height = height;
    }

    @Override
    public void setParent(TComponent parent) {
        this.parent = parent;
    }

    @Nullable
    @Override
    public TComponent getParent() {
        return parent;
    }

    @Override
    public void setParentScreen(@Nullable TScreen parentScreen) {
        this.parentScreen = parentScreen;
    }

    @Nullable
    @Override
    public TScreen getParentScreen() {
        return parentScreen;
    }

    @Override
    public int getXT() {
        return getX();
    }

    @Override
    public int getYT() {
        return getY();
    }

    @Override
    public Vector2i getPreferredSize() {
        return new Vector2i(getWidth(), 20);
    }

    @Override
    public Vector2i getSize() {
        return new Vector2i(getWidth(), height);
    }

    @Override
    public void tickT() {
    }

    @Override
    public void layout() {
    }

    @Override
    public void respond(Double value) {
        responders.forEach(consumer -> consumer.accept(value));
    }

    @Override
    public void addResponder(Consumer<Double> responder) {
        responders.add(responder);
    }

    @Override
    public void clearResponders() {
        responders.clear();
    }
}

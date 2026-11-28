package dev.mythlings.core;

/** Tracks one Mythling's active transformation and cooldown. Pure logic, saved/loaded by the entity. */
public final class FormTimer {
    private String formId; private FormKind kind; private int remaining; private int cooldown;

    public boolean active() { return formId != null; }
    public String formId() { return formId; }
    public FormKind kind() { return kind; }
    public int remaining() { return remaining; }
    public int cooldown() { return cooldown; }

    public FormResult check(boolean speciesHasForm) {
        if (!speciesHasForm) return FormResult.NO_FORM;
        if (active()) return FormResult.ALREADY_ACTIVE;
        if (cooldown > 0) return FormResult.COOLDOWN;
        return FormResult.OK;
    }

    public void start(Form f) { formId = f.id(); kind = f.kind(); remaining = f.kind().durationTicks; }

    /** Advances one tick. Returns true on the tick the form runs out. */
    public boolean tick() {
        if (!active()) { if (cooldown > 0) cooldown--; return false; }
        if (--remaining <= 0) { end(); return true; }
        return false;
    }

    public void end() {
        if (!active()) return;
        cooldown = kind.cooldownTicks; formId = null; kind = null; remaining = 0;
    }

    public void load(String id, int remainingTicks, int cooldownTicks) {
        Form f = id == null || id.isEmpty() ? null : Form.byId(id);
        if (f == null) { formId = null; kind = null; remaining = 0; }
        else { formId = f.id(); kind = f.kind(); remaining = Math.max(1, remainingTicks); }
        cooldown = Math.max(0, cooldownTicks);
    }
}

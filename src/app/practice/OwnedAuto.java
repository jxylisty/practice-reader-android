package app.practice;

/** Pure, fail-closed mutation policy for the app's built-in synthetic exercise only. */
final class OwnedAuto {
    enum Result { VERIFIED, ALREADY_VERIFIED, PRESERVED_INPUT, BLOCKED, READBACK_FAILED }
    interface Target {
        boolean live();
        String read();
        void write();
    }
    private OwnedAuto() {}
    static Result execute(Target target, String expected) {
        if (target == null || expected == null || expected.isEmpty() || !target.live()) return Result.BLOCKED;
        String before = target.read();
        if (before == null) return Result.BLOCKED;
        if (expected.equals(before)) return Result.ALREADY_VERIFIED;
        if (!before.isEmpty()) return Result.PRESERVED_INPUT;
        if (!target.live() || !"".equals(target.read())) return Result.BLOCKED;
        target.write();
        if (!target.live()) return Result.READBACK_FAILED;
        return expected.equals(target.read()) ? Result.VERIFIED : Result.READBACK_FAILED;
    }
}
package app.practice;
public final class OwnedAutoTest {
    static final class Target implements OwnedAuto.Target {
        String value="",written="4"; int writes, checks, failAt=999;
        public boolean live(){return ++checks<failAt;}
        public String read(){return value;}
        public void write(){writes++;value=written;}
    }
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        Target t=new Target();check(OwnedAuto.execute(t,"4")==OwnedAuto.Result.VERIFIED&&t.writes==1);
        check(OwnedAuto.execute(t,"4")==OwnedAuto.Result.ALREADY_VERIFIED&&t.writes==1);
        t=new Target();t.value="B";check(OwnedAuto.execute(t,"A")==OwnedAuto.Result.PRESERVED_INPUT&&t.writes==0);
        t=new Target();t.failAt=2;check(OwnedAuto.execute(t,"4")==OwnedAuto.Result.BLOCKED&&t.writes==0);
        t=new Target();t.written="3";check(OwnedAuto.execute(t,"4")==OwnedAuto.Result.READBACK_FAILED&&t.writes==1);
        t=new Target();t.failAt=3;check(OwnedAuto.execute(t,"4")==OwnedAuto.Result.READBACK_FAILED&&t.writes==1);
        System.out.println("OwnedAutoTest: 6 assertions passed");
    }
}
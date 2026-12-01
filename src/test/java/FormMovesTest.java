import dev.mythlings.core.*;
public class FormMovesTest {
    static int c=0,f=0; static void check(boolean ok,String w){c++; if(!ok){f++; System.out.println("FAIL: "+w);}}
    public static void main(String[] a){
        int n=Ability.all().size(); check(n>=2000,"2000+ moves, got "+n);
        check(MoveBook.all().size()>=1700,"book size "+MoveBook.all().size());
        java.util.Set<String> names=new java.util.HashSet<>(); for(Ability x:Ability.all()) check(names.add(x.name()),"unique "+x.name());
        for (MythType t: MythType.values()) for (AbilityKind k: AbilityKind.values()) {
            long cnt=MoveBook.all().stream().filter(x->x.type()==t&&x.kind()==k).count(); check(cnt>=18,t+" "+k+" "+cnt);}
        for(Ability x:Ability.all()){
            for(FormKind k:FormKind.values()){
                Ability b=FormMoves.boost(x,k); String pre=k==FormKind.MEGA?"mega:":"max:";
                check(b.id().equals(pre+x.id())&&Ability.byId(b.id())!=null&&Ability.byId(b.id()).name().equals(b.name()),"resolve "+b.id());
                check(!b.name().equals(x.name()),"renamed "+x.id());
                if(x.kind()==AbilityKind.MELEE||x.kind()==AbilityKind.RANGED||x.kind()==AbilityKind.AREA||x.kind()==AbilityKind.HEAL) check(b.power()>x.power(),"stronger "+x.id());
                check(AbilityAnims.has(b.id()),"anim "+b.id());
            }
            Ability m=FormMoves.boost(x,FormKind.MEGA), M=FormMoves.boost(x,FormKind.MAX);
            if(x.power()>0) check(M.power()>m.power(),"MAX > Mega "+x.id());
        }
        for(Form fm:Form.all()) for(Ability x:fm.abilities(Species.byId(fm.baseId()))) check(FormMoves.isBoosted(x.id()),"form move boosted "+fm.id());
        check(Ability.byId("mega:nope")==null&&Ability.byId("max:")==null,"bad ids null");
        // every ordinary species still gets a legal move set at every level
        for(Species s:Species.all()) for(int lv:new int[]{1,30,100,160}) check(!Learnset.moves(s,lv).isEmpty(),s.id());
        System.out.println("FormMovesTest: "+c+" checks, "+f+" failures, "+n+" base moves");
        if(f>0)System.exit(1);
    }
}

package darkember.JsonTweak;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Function;
/*****************************************************\
| Original implementation of JSONTweak by Dark Ember  |
| Do not remove this card. I will know.               |
\*****************************************************/
public abstract class JSONElement {
    public List<JSONModifier> unappliedModifiers;
    public JSONElement Traverse(Function<JSONElement,JSONElement> method){
        JSONElement x=method.apply(this);
        if(x==null){
            for (String key:this.ListChildNodes()) {
                JSONElement node=this.GetChild(key).Traverse(method);
                if(node!=null){
                    this.SetChild(key,node);
                }
            }
        }else{
            return x;
        }
        return this;
    }
    public abstract String Stringify();
    //Note: General use: 
    //String source; - the raw text content of the file to be modified
    //element=JSONElement.Parse();
    //element.unappliedModifiers=modifiersToApply.clone(); - clone the set of modifiers to apply and add them
    //source=element.Traverse(JsonElement::ApplyModifiers).Stringify(); - modify the original source
    //insert preexisting json parse code for parsing into Assets here
    public static JSONElement ApplyModifiers(JSONElement current){
        if(current.unappliedModifiers==null) return null;
        for(int i=0;i<current.unappliedModifiers.size();i++){
            JSONModifier m=current.unappliedModifiers.get(i);
            if(m.target.length()!=0){
                String t="";
                String t2="";
                if(m.target.charAt(0)=='['){
                    int j=1;
                    while(m.target.charAt(j)!=']'){
                        j++;
                    }
                    t=m.target.substring(1, j);
                    t2=m.target.substring(j+(1));
                    if(t2.length()!=0){
                        if(t2.charAt(0)=='.'){
                            t2=t2.substring(1);
                        }
                    }
                }else{
                    int j=0;
                    while(m.target.charAt(j)!='.'){
                        j++;
                    }
                    t=m.target.substring(0, j);
                    t2=m.target.substring(j+(1));
                    if(t2.length()!=0){
                        if(t2.charAt(0)=='.'){
                            t2=t2.substring(1);
                        }
                    }
                }
                m.target=t2;
                JSONElement e=current.GetChild(t);
                if(e!=null){
                    if(e.unappliedModifiers==null){
                        e.unappliedModifiers=new ArrayList<JSONModifier>();
                    }
                    e.unappliedModifiers.add(m);
                }
                current.unappliedModifiers.remove(i);
                i--;
            }
        }
        if(current.unappliedModifiers.size()!=0){
            List<JSONModifier> StageAModifiers=new ArrayList<JSONModifier>();
            if(current instanceof JSONList listElement){
                for(int i=0;i<current.unappliedModifiers.size();i++){
                    JSONModifier m=current.unappliedModifiers.get(i);
                    if(m instanceof JSONListPushModifier){
                        StageAModifiers.add(m);
                    }
                }
                StageAModifiers.sort((a,b)->((JSONListPushModifier)a).pushIndex-((JSONListPushModifier)b).pushIndex);
                for (JSONModifier modifier : StageAModifiers) {
                    listElement.values.add(((JSONListPushModifier)modifier).pushIndex, ((JSONListPushModifier)modifier).PushObject);
                }
            }
            if(current instanceof JSONTree treeElement){
                for(int i=0;i<current.unappliedModifiers.size();i++){
                    JSONModifier m=current.unappliedModifiers.get(i);
                    if(m instanceof JSONElementAddModifier eAdd){
                        StageAModifiers.add(eAdd);
                    }
                }
                for (JSONModifier modifier : StageAModifiers) {
                    JSONElement e=treeElement.GetChild(((JSONElementAddModifier)modifier).TargetKey);
                    if(e!=null){
                        e.unappliedModifiers.add(((JSONElementAddModifier)modifier).FailAlreadyPresentModifier);
                    }else{
                        treeElement.SetChild(((JSONElementAddModifier)modifier).TargetKey,((JSONElementAddModifier)modifier).AddObject);
                    }
                }
            }
            List<JSONWrapModifier> StageBModifiers=new ArrayList<JSONWrapModifier>();
            for(int i=0;i<current.unappliedModifiers.size();i++){
                JSONModifier m=current.unappliedModifiers.get(i);
                if(m instanceof JSONWrapModifier wrapModifier){
                    StageBModifiers.add(wrapModifier);
                }
            }
            current.unappliedModifiers.clear();
            boolean shouldReturn=false;
            for(JSONWrapModifier wrap:StageBModifiers){
                shouldReturn=true;
                JSONElement e=current;
                current=wrap.WrapObject;
                current=current.Traverse((element)->{return ((element instanceof JSONStringValue sval)&&(sval.value==wrap.OriginalMarker))?e:null;});
            }
            if(shouldReturn){
                current=current.Traverse(JSONElement::ApplyModifiers);
                return current;
            }
        }
        return null;
    }
    public abstract void SetChild(String child,JSONElement element);
    public abstract JSONElement GetChild(String child);
    public abstract Iterable<String> ListChildNodes();
    public static JSONElement Parse(String b){
        int[] x={0};
        return ReadValue(b, x);
    }
    private static JSONElement ReadObject(String b, int[] i){
        JSONTree l=new JSONTree();
        l.keyValueMap=new HashMap<String,JSONElement>();
        i[0]+=1;

        ReadWhitespace(b, i);
        while(b.charAt(i[0])!='}'){
            ReadWhitespace(b, i);
            String s=ReadString(b, i);
            ReadWhitespace(b, i);
            i[0]+=1;
            JSONElement e=ReadValue(b, i);
            l.keyValueMap.put(s,e);
            if(b.charAt(i[0])==','){
                i[0]+=1;
            }
        }
        i[0]+=1;
        return l;
    }
    private static void ReadWhitespace(String b, int[] i){
        char c=b.charAt(i[0]);
        while((c==' ')||(c=='\n')||(c=='\r')||(c=='\t')){
            i[0]+=1;
            c=b.charAt(i[0]);
        }
        return;
    }
    private static String ReadString(String b, int[] i){
        byte state=0;
        String s="";
        i[0]+=1;
        while (true) {
            switch (state) {
                case 0:
                    if(b.charAt(i[0])=='"'){
                        i[0]+=1;
                        return s;
                    }
                    if(b.charAt(i[0])=='\\'){
                        i[0]+=1;
                        state=1;
                        break;
                    }
                    s+=b.charAt(i[0]);
                    i[0]+=1;
                    break;
                case 1:
                    switch (b.charAt(i[0])) {
                        case '"':
                            s+='"';
                            break;
                        case '\\':
                            s+='\\';
                            break;
                        case '/':
                            s+='/';
                            break;
                        case 'b':
                            s+='\b';
                            break;
                        case 'f':
                            s+='\f';
                            break;
                        case 'n':
                            s+='\n';
                            break;
                        case 'r':
                            s+='\r';
                            break;
                        case 't':
                            s+='\t';
                            break;
                        case 'u':
                            s+=(char)Integer.parseInt(b.substring(i[0], i[0]+4), 16);
                            i[0]+=4;
                            break;
                        default:
                            s+=b.charAt(i[0]);
                            break;
                    }
                    i[0]+=1;
                    state=0;
                    break;
            }
        }
    }
    private static JSONElement ReadArray(String b, int[] i){
        JSONList l=new JSONList();
        l.values=new ArrayList<JSONElement>();
        i[0]+=1;

        ReadWhitespace(b, i);
        while(b.charAt(i[0])!=']'){
            l.values.add(ReadValue(b, i));
            if(b.charAt(i[0])==','){
                i[0]+=1;
            }
        }
        i[0]+=1;
        return l;
    }
    private static JSONElement ReadValue(String b, int[] i){
        ReadWhitespace(b, i);
        JSONElement r=null;
        switch (b.charAt(i[0])) {
            case '"':
                r=new JSONStringValue(ReadString(b, i));
            case '{':
                r= ReadObject(b, i);
            case '[':
                r= ReadArray(b, i);
            case 't':
                i[0]+=4;
                r= new JSONBooleanValue(true);
            case 'f':
                i[0]+=5;
                r= new JSONBooleanValue(false);
            case 'n':
                i[0]+=4;
                r= new JSONNullValue();
            default:
                r=ReadNumber(b, i);
                break;
        }
        ReadWhitespace(b, i);
        return r;
    }
    private static JSONElement ReadNumber(String b, int[] i){
        byte currentStep=0;
        boolean negate=false;
        long start=0;
        boolean hasFraction=false;
        double fractionmult=0.1;
        double fraction=0;
        int exponent=0;
        boolean exponentNegative=false;
        while(true){
            switch (currentStep) {
                case 0:
                    if(b.charAt(i[0])=='-'){
                        negate=true;
                        i[0]+=1;
                    }
                    currentStep=1;
                    break;
                case 1:
                    if(b.charAt(i[0])=='0'){
                        i[0]+=1;
                        currentStep=3;
                        break;
                    }
                    switch (b.charAt(i[0])) {
                        case '0':
                            start+=0;
                            break;
                        case '1':
                            start+=1;
                            break;
                        case '2':
                            start+=2;
                            break;
                        case '3':
                            start+=3;
                            break;
                        case '4':
                            start+=4;
                            break;
                        case '5':
                            start+=5;
                            break;
                        case '6':
                            start+=6;
                            break;
                        case '7':
                            start+=7;
                            break;
                        case '8':
                            start+=8;
                            break;
                        case '9':
                            start+=9;
                            break;
                    }
                    i[0]+=1;
                    currentStep=2;
                    break;
                case 2:
                    switch (b.charAt(i[0])) {
                        case '0':
                            start*=10;
                            start+=0;
                            break;
                        case '1':
                            start*=10;
                            start+=1;
                            break;
                        case '2':
                            start*=10;
                            start+=2;
                            break;
                        case '3':
                            start*=10;
                            start+=3;
                            break;
                        case '4':
                            start*=10;
                            start+=4;
                            break;
                        case '5':
                            start*=10;
                            start+=5;
                            break;
                        case '6':
                            start*=10;
                            start+=6;
                            break;
                        case '7':
                            start*=10;
                            start+=7;
                            break;
                        case '8':
                            start*=10;
                            start+=8;
                            break;
                        case '9':
                            start*=10;
                            start+=9;
                            break;
                        default:
                            currentStep=3;
                            i[0]-=1;
                            break;
                    }
                    i[0]+=1;
                    break;
                case 3:
                    if(b.charAt(i[0])=='.'){
                        i[0]+=1;
                        currentStep=4;
                        hasFraction=true;
                    }else{
                        currentStep=5;
                    }
                    break;
                case 4:
                    switch (b.charAt(i[0])) {
                        case '0':
                            fraction+=0;
                            break;
                        case '1':
                            fraction+=1*fractionmult;
                            break;
                        case '2':
                            fraction+=2*fractionmult;
                            break;
                        case '3':
                            fraction+=3*fractionmult;
                            break;
                        case '4':
                            fraction+=4*fractionmult;
                            break;
                        case '5':
                            fraction+=5*fractionmult;
                            break;
                        case '6':
                            fraction+=6*fractionmult;
                            break;
                        case '7':
                            fraction+=7*fractionmult;
                            break;
                        case '8':
                            fraction+=8*fractionmult;
                            break;
                        case '9':
                            fraction+=9*fractionmult;
                            break;
                        default:
                            currentStep=5;
                            i[0]-=1;
                            break;
                    }
                    fractionmult*=0.1;
                    i[0]+=1;
                    break;
                case 5:
                    switch (b.charAt(i[0])) {
                        case 'E':
                        case 'e':
                            currentStep=6;
                            i[0]+=1;
                            break;
                        default:
                            currentStep=7;
                            break;
                    }
                    break;
                case 6:
                    switch (b.charAt(i[0])) {
                        case '-':
                            exponentNegative=true;
                        case '+':
                            i[0]+=1;
                            break;
                    }
                    switch (b.charAt(i[0])) {
                        case '0':
                            exponent*=10;
                            exponent+=0;
                            break;
                        case '1':
                            exponent*=10;
                            exponent+=1;
                            break;
                        case '2':
                            exponent*=10;
                            exponent+=2;
                            break;
                        case '3':
                            exponent*=10;
                            exponent+=3;
                            break;
                        case '4':
                            exponent*=10;
                            exponent+=4;
                            break;
                        case '5':
                            exponent*=10;
                            exponent+=5;
                            break;
                        case '6':
                            exponent*=10;
                            exponent+=6;
                            break;
                        case '7':
                            exponent*=10;
                            exponent+=7;
                            break;
                        case '8':
                            exponent*=10;
                            exponent+=8;
                            break;
                        case '9':
                            exponent*=10;
                            exponent+=9;
                            break;
                        default:
                            currentStep=7;
                            i[0]-=1;
                            break;
                    }
                    i[0]+=1;
                    break;
                default:
                    if(exponentNegative){
                        exponent=-exponent;
                    }
                    if(hasFraction){
                        return new JSONDecimalValue((negate?-1:1)*(start+fraction)*Math.pow(10, exponent));
                    }else{
                        return new JSONIntegerValue((negate?-1:1)*start*(long)Math.pow(10, exponent));
                    }
            }
        }
    }
}

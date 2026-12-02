package darkember.JsonTweak;

import java.util.HashSet;
import java.util.List;
/*****************************************************\
| Original implementation of JSONTweak by Dark Ember  |
| Do not remove this card. I will know.               |
\*****************************************************/
public class JSONList extends JSONElement {
    public List<JSONElement> values;
    public String Stringify(){
        String v="[";
        boolean n=false;
        for(int i=0;i<values.size();i++){
            if(n) v+=",";
            n=true;
            v+="\n\t"+values.get(i).Stringify().replaceAll("\n","\n    ");
        }
        if(n) v+="\n";
        return v+"]";
    }
    public void SetChild(String child,JSONElement value){
        try{
            values.set(Integer.parseInt(child),value);
        }catch(NumberFormatException e){
            
        }
    };
    public JSONElement GetChild(String child){
        try{
            return values.get(Integer.parseInt(child));
        }catch(NumberFormatException e){
            return null;
        }
    }
    public Iterable<String> ListChildNodes(){
        HashSet<String> s=new HashSet<String>(values.size());
        for(int i=0;i<values.size();i++){
            s.add(String.valueOf(i));
        }
        return s;
    }
}

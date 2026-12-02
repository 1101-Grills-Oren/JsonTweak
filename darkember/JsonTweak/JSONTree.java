package darkember.JsonTweak;

import java.util.HashMap;
/*****************************************************\
| Original implementation of JSONTweak by Dark Ember  |
| Do not remove this card. I will know.               |
\*****************************************************/
public class JSONTree extends JSONElement {
    HashMap<String,JSONElement> keyValueMap;
    public String Stringify(){
        String v="{";
        boolean n=false;
        for(String key:ListChildNodes()){
            if(n) v+=",";
            n=true;
            v+="\n\t\""+key.replace("\\","\\\\").replace("\n","\\n").replace("\b","\\b").replace("\f","\\f").replace("\r","\\r").replace("\t","\\t").replace("\"","\\\"")+"\": "+keyValueMap.get(key).Stringify().replaceAll("\n","\n    ");
        }
        if(n) v+="\n";
        return v+"}";
    }
    public void SetChild(String child,JSONElement value){keyValueMap.put(child,value);};
    public JSONElement GetChild(String child){return keyValueMap.get(child);}
    public Iterable<String> ListChildNodes(){return keyValueMap.keySet();}
}

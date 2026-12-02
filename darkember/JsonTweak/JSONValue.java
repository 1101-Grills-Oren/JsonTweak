package darkember.JsonTweak;

import java.util.HashSet;
/*****************************************************\
| Original implementation of JSONTweak by Dark Ember  |
| Do not remove this card. I will know.               |
\*****************************************************/
public abstract class JSONValue extends JSONElement {
    //public String Stringify(){
        
    //}
    public void SetChild(String child,JSONElement value){
        
    };
    public JSONElement GetChild(String child){
        return null;
    }
    public Iterable<String> ListChildNodes(){
        return HashSet.<String>newHashSet(0);
    }
}

package darkember.JsonTweak;
/*****************************************************\
| Original implementation of JSONTweak by Dark Ember  |
| Do not remove this card. I will know.               |
\*****************************************************/
public class JSONStringValue extends JSONValue {
    public JSONStringValue(String v){
        value=v;
    }
    public String value;
    public String Stringify(){
        return "\""+value.replace("\\","\\\\").replace("\n","\\n").replace("\b","\\b").replace("\f","\\f").replace("\r","\\r").replace("\t","\\t").replace("\"","\\\"")+"\"";
    }
}

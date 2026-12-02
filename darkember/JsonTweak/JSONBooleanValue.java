package darkember.JsonTweak;
/*****************************************************\
| Original implementation of JSONTweak by Dark Ember  |
| Do not remove this card. I will know.               |
\*****************************************************/
public class JSONBooleanValue extends JSONValue {
    public JSONBooleanValue(boolean v){
        value=v;
    }
    public boolean value;
    public String Stringify(){
        return value?"true":"false";
    }
}

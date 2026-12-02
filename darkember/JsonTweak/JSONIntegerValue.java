package darkember.JsonTweak;
/*****************************************************\
| Original implementation of JSONTweak by Dark Ember  |
| Do not remove this card. I will know.               |
\*****************************************************/
public class JSONIntegerValue extends JSONValue {
    public JSONIntegerValue(long v){
        value=v;
    }
    public long value;
    public String Stringify(){
        return String.valueOf(value);
    }
}

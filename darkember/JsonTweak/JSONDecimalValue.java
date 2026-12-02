package darkember.JsonTweak;
/*****************************************************\
| Original implementation of JSONTweak by Dark Ember  |
| Do not remove this card. I will know.               |
\*****************************************************/
public class JSONDecimalValue extends JSONValue {
    public JSONDecimalValue(double v){
        value=v;
    }
    public double value;
    public String Stringify(){
        return String.valueOf(value);
    }
}

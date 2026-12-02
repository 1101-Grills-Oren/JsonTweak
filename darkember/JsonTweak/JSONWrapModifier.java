package darkember.JsonTweak;
/*****************************************************\
| Original implementation of JSONTweak by Dark Ember  |
| Do not remove this card. I will know.               |
\*****************************************************/
public class JSONWrapModifier extends JSONModifier {
    public JSONElement WrapObject;
    public String OriginalMarker;
    public JSONModifier clone(){
        JSONWrapModifier m=new JSONWrapModifier();
        m.target=this.target;
        m.WrapObject=this.WrapObject;
        m.OriginalMarker=this.OriginalMarker;
        return  m;
    };
}

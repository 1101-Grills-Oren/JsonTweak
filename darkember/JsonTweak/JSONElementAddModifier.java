package darkember.JsonTweak;
/*****************************************************\
| Original implementation of JSONTweak by Dark Ember  |
| Do not remove this card. I will know.               |
\*****************************************************/
public class JSONElementAddModifier extends JSONModifier {
    public JSONElement AddObject;
    public String TargetKey;
    public JSONModifier FailAlreadyPresentModifier;
    public JSONModifier clone(){
        JSONElementAddModifier m=new JSONElementAddModifier();
        m.target=this.target;
        m.AddObject=this.AddObject;
        m.TargetKey=this.TargetKey;
        m.FailAlreadyPresentModifier=this.FailAlreadyPresentModifier;
        return  m;
    };
}

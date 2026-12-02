package darkember.JsonTweak;
/*****************************************************\
| Original implementation of JSONTweak by Dark Ember  |
| Do not remove this card. I will know.               |
\*****************************************************/
public class JSONListPushModifier extends JSONModifier {
    public JSONElement PushObject;
    public int pushIndex;
    public JSONModifier clone(){
        JSONListPushModifier m=new JSONListPushModifier();
        m.target=this.target;
        m.PushObject=this.PushObject;
        m.pushIndex=this.pushIndex;
        return  m;
    };
}

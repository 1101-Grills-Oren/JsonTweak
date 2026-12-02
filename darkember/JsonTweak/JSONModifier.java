package darkember.JsonTweak;
/*****************************************************\
| Original implementation of JSONTweak by Dark Ember  |
| Do not remove this card. I will know.               |
\*****************************************************/
public abstract class JSONModifier {
    public String target;
    public static JSONModifier FromJSON(JSONTree t){
        JSONElement e=t.GetChild("Type");
        if((e!=null)&&(e instanceof JSONStringValue s)){
            JSONModifier m=null;
            if(s.value=="WRAP"){
                m=new JSONWrapModifier();
                m.target=((JSONStringValue)(t.GetChild("Target"))).value;
                ((JSONWrapModifier)m).WrapObject=((t.GetChild("WrapObject")));
                ((JSONWrapModifier)m).OriginalMarker=((JSONStringValue)(t.GetChild("OriginalMarker"))).value;
                return m;
            }
            if(s.value=="LIST_PUSH"){
                m=new JSONListPushModifier();
                m.target=((JSONStringValue)(t.GetChild("Target"))).value;
                ((JSONListPushModifier)m).PushObject=((t.GetChild("PushObject")));
                ((JSONListPushModifier)m).pushIndex=(int)((JSONIntegerValue)(t.GetChild("PushIndex"))).value;
                return m;
            }
            if(s.value=="ELEMENT_ADD"){
                m=new JSONElementAddModifier();
                m.target=((JSONStringValue)(t.GetChild("Target"))).value;
                ((JSONElementAddModifier)m).AddObject=((t.GetChild("AddObject")));
                ((JSONElementAddModifier)m).TargetKey=((JSONStringValue)(t.GetChild("TargetKey"))).value;
                ((JSONElementAddModifier)m).FailAlreadyPresentModifier=JSONModifier.FromJSON((JSONTree)t.GetChild("FailAlreadyPresentModifier"));
                return m;
            }
        }
        return null;
    }
    //Note: when adding a modifier to a JSONElement from a static registry, MAKE SURE TO CLONE to avoid tainting the originals.
}

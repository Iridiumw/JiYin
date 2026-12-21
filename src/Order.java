package cn.jiyin.player;

import java.util.*;
import org.json.*;

final class Order {
 static final int REPEAT=0, ONE=1, RANDOM=2, ONCE=3;
 int index,mode,priority=-1,revision;
 JSONArray list=new JSONArray();
 final ArrayList<Integer> bag=new ArrayList<>(),past=new ArrayList<>();
 void reset(){bag.clear();past.clear();priority=-1;revision++;}
 void set(int n){if(n>=0&&n<=3){mode=n;bag.clear();past.clear();revision++;}}
 void select(int n){index=n;reset();}
 int next(boolean automatic,int delta){
  int count=list.length();
  if(count==0)return -1;
  if(delta<0){
   priority=-1;
   if(mode==RANDOM&&!past.isEmpty()){bag.remove((Integer)index);bag.add(index);return past.remove(past.size()-1);}
   return (index+count-1)%count;
  }
  if(priority>=0){int n=priority;priority=-1;if(mode==RANDOM)past.add(index);return n;}
  if(automatic&&mode==ONE)return index;
  if(automatic&&mode==ONCE&&index==count-1)return -1;
  if(mode==RANDOM&&count>1){
   if(bag.isEmpty()){
    for(int i=0;i<count;i++)if(i!=index)bag.add(i);
    Collections.shuffle(bag);
   }
   if(past.size()>=count)past.remove(0);
   past.add(index);return bag.remove(bag.size()-1);
  }
  return (index+1)%count;
 }
 boolean same(JSONObject a,JSONObject b){
  if(a==null||b==null)return false;
  if(a.optLong("nid",0)>0&&b.optLong("nid",0)>0)return a.optLong("nid")==b.optLong("nid");
  return a.optString("bv").equals(b.optString("bv"))&&a.optInt("p",1)==b.optInt("p",1);
 }
 // Return true only when the current item was removed.
 boolean edit(String action,int at,JSONObject song)throws Exception{
  if(list.length()==0)return false;
  ArrayList<JSONObject> items=new ArrayList<>();
  for(int i=0;i<list.length();i++)items.add(list.getJSONObject(i));
  JSONObject now=items.get(index);
  JSONObject pinned=priority>=0?items.get(priority):null;
  boolean removed=false;
  if("insert".equals(action)||"append".equals(action)){
   if(same(song,now))return false;
   for(int i=items.size()-1;i>=0;i--)if(same(song,items.get(i))){
    if("append".equals(action))return false;
    song=items.remove(i);
   }
   if("insert".equals(action)){items.add(items.indexOf(now)+1,song);pinned=song;}else items.add(song);
  }else{
   if(at<0||at>=items.size())return false;
   JSONObject target=items.get(at);
   if("remove".equals(action)){items.remove(at);removed=target==now;}
   else if("pin".equals(action)&&target!=now){items.remove(at);items.add(items.indexOf(now)+1,target);pinned=target;}
   else if("up".equals(action)&&at>0){Collections.swap(items,at,at-1);pinned=null;}
   else if("down".equals(action)&&at<items.size()-1){Collections.swap(items,at,at+1);pinned=null;}
   else return false;
  }
  reset();list=new JSONArray(items);
  index=removed?(at<items.size()?at:0):items.indexOf(now);
  if(!removed&&pinned!=null)priority=items.indexOf(pinned);
  return removed;
 }
}

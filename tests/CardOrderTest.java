package com.jeremykenedy.firetv.ui;
import java.util.*;
public final class CardOrderTest {
 private static String key(char c){char[] x=new char[64];Arrays.fill(x,c);return new String(x);}
 private static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args){
  String feed=key('a'),other=key('b'),one=key('1'),two=key('2'),three=key('3'),newItem=key('4');
  List<String> published=Arrays.asList(one,two,three);Set<String> saved=new HashSet<>();
  saved=CardOrderRules.move(saved,other,published,three,-1);Set<String> untouched=new HashSet<>(saved);
  saved=CardOrderRules.move(saved,feed,published,two,-1);
  check(CardOrderRules.ordered(published,saved,feed).equals(Arrays.asList(two,one,three)));
  check(saved.containsAll(untouched));
  check(CardOrderRules.ordered(Arrays.asList(three,one,newItem,two),saved,feed).equals(Arrays.asList(two,one,three,newItem)));
  check(CardOrderRules.ordered(Arrays.asList(one,newItem),saved,feed).equals(Arrays.asList(one,newItem)));
  saved=CardOrderRules.move(saved,feed,published,two,1);
  check(CardOrderRules.ordered(published,saved,feed).equals(published));
  List<String> partial=Arrays.asList(one,three,newItem);
  saved=CardOrderRules.move(saved,feed,partial,one,1);
  check(CardOrderRules.ordered(partial,saved,feed).equals(Arrays.asList(three,one,newItem)));
  List<String> restored=Arrays.asList(newItem,three,one,two);
  check(CardOrderRules.ordered(restored,saved,feed).equals(Arrays.asList(three,two,one,newItem)));
  saved=CardOrderRules.move(saved,feed,Arrays.asList(newItem,three),newItem,-1);
  check(CardOrderRules.ordered(restored,saved,feed).equals(Arrays.asList(newItem,two,one,three)));
  check(saved.containsAll(untouched));
  check(CardOrderRules.withoutFeeds(saved,Collections.singleton(feed)).equals(untouched));
  check(CardOrderRules.withoutFeeds(saved,Collections.singleton(newItem)).equals(saved));
  check(CardOrderRules.withoutFeeds(saved,new HashSet<>(Arrays.asList(feed,other))).isEmpty());
  for(String record:saved)check(CardOrderRules.valid(record)&&!record.contains("intent"));
  check(!CardOrderRules.valid(feed+":9999:"+one));
  try{CardOrderRules.move(saved,feed,published,newItem,-1);throw new AssertionError();}catch(IllegalArgumentException expected){}
 }
}

import java.util.*;
class Url{
    int id;
    String shortUrl;
    String longUrl;
    Url(int id,String longUrl){
        this.id=id;
        this.longUrl=longUrl;
    }
}
interface ShortningStrategy{
    String shorten(int id);
}
class Base62ShortningStrategy implements ShortningStrategy{
    String base="abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    public String shorten(int id){
        StringBuilder sb=new StringBuilder();
        while(id!=0){
            int val=id%62;
            id/=62;
            sb.append(base.charAt(val));
        }
        sb.reverse();
        return sb.toString();
    }
}
class UrlShortner{
    static int count=1;
    Map<String,Url>longToShort;
    Map<String,String>shortToLong;
    ShortningStrategy strategy;
    UrlShortner(ShortningStrategy strategy){
        this.strategy=strategy;
        longToShort=new HashMap<>();
        shortToLong=new HashMap<>();
    }
    String getShortUrl(String longUrl){
        Url url=longToShort.get(longUrl);
        if(url!=null){
            return url.shortUrl;
        }
        url=new Url(count++, longUrl);
        String s=strategy.shorten(url.id);
        url.shortUrl=s;
        longToShort.put(longUrl,url);
        shortToLong.put(s, longUrl);
        return s;
    }
    String getLongUrl(String shortUrl){
        if(shortToLong.get(shortUrl)==null){
            System.out.println("Short url doesn't exist");
            return null;
        }
        return shortToLong.get(shortUrl);
    }
}
public class UrlShortnerSystem {
    public static void main(String[] args) {
        UrlShortner urlShortner=new UrlShortner(new Base62ShortningStrategy());
        String sh=urlShortner.getShortUrl("https://leetcode.com/u/Bhola_Paul/");
        System.out.println(sh);
        String lng=urlShortner.getLongUrl(sh);
        System.out.println(lng);
    }
}

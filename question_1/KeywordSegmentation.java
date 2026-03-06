import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KeywordSegmentation {
    public List<String> segmentKeywords(String userQuery, List<String> dictionary) {
        Map<String, List<String>> memo = new HashMap<>();
        return backtrack(userQuery, dictionary, memo);
    }

    private List<String> backtrack(String s, List<String> wordDict, Map<String, List<String>> memo) {
        if (memo.containsKey(s)) {
            return memo.get(s);
        }
        List<String> result = new ArrayList<>();
        if (s.isEmpty()) {
            result.add("");
            return result;
        }
        for (String word : wordDict) {
            if (s.startsWith(word)) {
                List<String> subList = backtrack(s.substring(word.length()), wordDict, memo);
                for (String sub : subList) {
                    result.add(word + (sub.isEmpty() ? "" : " ") + sub);
                }
            }
        }
        memo.put(s, result);
        return result;
    }

    public static void main(String[] args) {
        KeywordSegmentation ks = new KeywordSegmentation();
        List<String> dict1 = Arrays.asList("nepal", "trekking", "guide", "nepaltrekking");
        System.out.println(ks.segmentKeywords("nepaltrekkingguide", dict1));

        List<String> dict2 = Arrays.asList("visit", "kathmandu", "nepal", "visitkathmandu", "kathmandunepal");
        System.out.println(ks.segmentKeywords("visitkathmandunepal", dict2));

        List<String> dict3 = Arrays.asList("everest", "hiking", "trek");
        System.out.println(ks.segmentKeywords("everesthikingtrail", dict3));
    }
}

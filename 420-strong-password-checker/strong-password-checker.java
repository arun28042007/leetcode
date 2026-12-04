class Solution {
    public int strongPasswordChecker(String s) {
        int n = s.length();
        boolean lo = false, up = false, di = false;
        for (char c : s.toCharArray()) {
            if (Character.isLowerCase(c)) lo = true;
            else if (Character.isUpperCase(c)) up = true;
            else if (Character.isDigit(c)) di = true;
        }
        int missing = (lo ? 0 : 1) + (up ? 0 : 1) + (di ? 0 : 1);

        int replace = 0, one = 0, two = 0;
        for (int i = 0; i < n; ) {
            int j = i;
            while (j < n && s.charAt(j) == s.charAt(i)) j++;
            int len = j - i;
            if (len >= 3) {
                replace += len / 3;
                if (len % 3 == 0) one++;
                else if (len % 3 == 1) two++;
            }
            i = j;
        }

        if (n < 6) {
            return Math.max(6 - n, Math.max(missing, replace));
        } else if (n <= 20) {
            return Math.max(missing, replace);
        } else {
            int del = n - 20;
            int d = del;
            int use1 = Math.min(d, one);
            replace -= use1;
            d -= use1;
            int use2 = Math.min(d / 2, two);
            replace -= use2;
            d -= use2 * 2;
            replace -= d / 3;
            if (replace < 0) replace = 0;
            return del + Math.max(missing, replace);
        }
    }
}
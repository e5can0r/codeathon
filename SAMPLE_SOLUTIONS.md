# Sample Solutions for Test Contest

Use these solutions to test your contest platform!

## Problem 1: Sum of Two Numbers

### Python
```python
a, b = map(int, input().split())
print(a + b)
```

### JavaScript
```javascript
const readline = require('readline');
const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout
});

rl.on('line', (line) => {
    const [a, b] = line.split(' ').map(Number);
    console.log(a + b);
    rl.close();
});
```

### Java
```java
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int a = sc.nextInt();
        int b = sc.nextInt();
        System.out.println(a + b);
        sc.close();
    }
}
```

### C++
```cpp
#include <iostream>
using namespace std;

int main() {
    int a, b;
    cin >> a >> b;
    cout << a + b << endl;
    return 0;
}
```

---

## Problem 2: Find Maximum

### Python
```python
a, b, c = map(int, input().split())
print(max(a, b, c))
```

### JavaScript
```javascript
const readline = require('readline');
const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout
});

rl.on('line', (line) => {
    const [a, b, c] = line.split(' ').map(Number);
    console.log(Math.max(a, b, c));
    rl.close();
});
```

### Java
```java
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int a = sc.nextInt();
        int b = sc.nextInt();
        int c = sc.nextInt();
        System.out.println(Math.max(a, Math.max(b, c)));
        sc.close();
    }
}
```

### C++
```cpp
#include <iostream>
#include <algorithm>
using namespace std;

int main() {
    int a, b, c;
    cin >> a >> b >> c;
    cout << max({a, b, c}) << endl;
    return 0;
}
```

---

## Problem 3: Palindrome String

### Python
```python
s = input().strip()
if s == s[::-1]:
    print("YES")
else:
    print("NO")
```

### JavaScript
```javascript
const readline = require('readline');
const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout
});

rl.on('line', (line) => {
    const s = line.trim();
    const reversed = s.split('').reverse().join('');
    console.log(s === reversed ? "YES" : "NO");
    rl.close();
});
```

### Java
```java
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String s = sc.nextLine().trim();
        String reversed = new StringBuilder(s).reverse().toString();
        System.out.println(s.equals(reversed) ? "YES" : "NO");
        sc.close();
    }
}
```

### C++
```cpp
#include <iostream>
#include <string>
#include <algorithm>
using namespace std;

int main() {
    string s;
    cin >> s;
    string reversed = s;
    reverse(reversed.begin(), reversed.end());
    cout << (s == reversed ? "YES" : "NO") << endl;
    return 0;
}
```

---

## Testing Instructions

1. **Join the contest** with any username
2. **Select a problem** from the tabs
3. **Choose your language** from the dropdown
4. **Copy and paste** one of the solutions above
5. **Submit** and watch the real-time status updates!

The submission should go through these states:
- Queued → Running → Accepted (if correct)

You should see:
- ✅ Test cases passed
- 💯 Score awarded
- 📊 Leaderboard updated

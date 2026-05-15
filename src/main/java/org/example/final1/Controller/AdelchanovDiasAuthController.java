package org.example.final1.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.final1.DTO.AdelchanovDiasAuthRequest;
import org.example.final1.DTO.AdelchanovDiasAuthResponse;
import org.example.final1.DTO.AdelchanovDiasRegisterRequest;
import org.example.final1.Service.AdelchanovDiasAuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Registration and Login endpoints")
public class AdelchanovDiasAuthController {

    private final AdelchanovDiasAuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<AdelchanovDiasAuthResponse> register(@Valid @RequestBody AdelchanovDiasRegisterRequest request) {
        AdelchanovDiasAuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    @Operation(summary = "Login and get JWT token")
    public ResponseEntity<AdelchanovDiasAuthResponse> login(@Valid @RequestBody AdelchanovDiasAuthRequest request) {
        AdelchanovDiasAuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/factorial/{number}")
    public long factorial(@PathVariable int number) {

        int sum = 1;
        for (int i = 1; i < number + 1; i++) {

            sum = sum * i;
        }
        return sum;
    }


    @GetMapping("/prime/{number}")
    public String prime(@PathVariable int number) {

        for (int i = 2; i < number; i++) {
                if (number % i == 0){
                    return "no prime";
                }
        }
        return "prime";
    }

    @GetMapping("/fibo/{number}")
    public List<Integer> fibo(@PathVariable int number) {
        int first=0;
        int second=1;
        int sum=0;
        List<Integer> list=new ArrayList<>();

        for(int i=0;i<number;i++){

            sum=first+second;
            first=second;
            second=sum;
            list.add(sum);
        }
        return list;

    }
    @GetMapping("/reverse/{sentence}")
    public String reverse(@PathVariable String sentence) {
        String reversed=new StringBuilder(sentence).reverse().toString();
        return reversed;

    }
    @GetMapping("/vowels/{sentence}")
    public String vowels(@PathVariable String sentence) {
        String check="aeiuo";
        for(int i=0;i<sentence.length();i++){
            char c=Character.toLowerCase(sentence.charAt(i));
            if(check.contains(String.valueOf(c))){
                return "contain vowels";
            }
        }
        return "no vowels";

    }

    @GetMapping("/palindrome/{sentence}")
    public String palindrome(@PathVariable String sentence) {
        String reverse = new StringBuilder(sentence).reverse().toString();
        if (sentence.equals(reverse)) {
            return "palindrome";
        }
        return "no palindrome";
    }

    @GetMapping("/sort")
    public List<Integer> sort(@RequestParam List<Integer> numbers) {
        Collections.sort(numbers);
        return numbers;

    }

    @GetMapping("/sort/max")
    public int sortMax(@RequestParam List<Integer> numbers) {
        int max=Collections.max(numbers);
        return max;

    }

    @GetMapping("/sort/min")
    public int sortMin(@RequestParam List<Integer> numbers) {
        int min=Collections.min(numbers);
        return min;

    }

    @GetMapping("/summax")
    public int sumMax(@RequestParam List<Integer> numbers) {
        int  sum=0;
        for(int number : numbers){
            sum+=number;
        }
        return sum;

    }

    @GetMapping("/average")
    public int average(@RequestParam List<Integer> numbers) {
        int  sum=0;
        int average=0;
        for(int number : numbers){
            sum+=number;
            average = sum / numbers.size();
        }
        return average;

    }
    @GetMapping("/duplicate")
    public List<Integer> duplicate(@RequestParam List<Integer> list) {
        Set<Integer> first=new LinkedHashSet<>(list);
        List<Integer> result=new ArrayList<>(first);
        return result;
    }

    @GetMapping("/words")
    public int words(@RequestParam String sentence) {
        String[] words=sentence.split("\\s+");
        return words.length;
    }

    @GetMapping("/celciumtofaren/{degree}")
    public double celciumtofaren(@PathVariable double degree) {
        double  result=(degree*1.8)+32.0;
        return result;

    }
    @GetMapping("/farentocelcium/{degree}")
    public double farentocelcium(@PathVariable double degree) {
        double  result=(degree-32.0)/1.8;
        return result;

    }
    private static final String chars="qwertyuiopasdfghjklzxcvbnm,./1234567890";
    private static final SecureRandom random=new SecureRandom();
    @GetMapping("/password/{length}")
    public String password(@PathVariable int length) {
        StringBuilder password=new StringBuilder();
        for(int i=0;i<length;i++){
            int index=random.nextInt(chars.length());
            password.append(chars.charAt(index));
        }
        return password.toString();
    }

    @GetMapping("/power/{number}/{power}")
    public double power(@PathVariable int power,@PathVariable int number) {
        return Math.pow(number,power);
    }

    @GetMapping("/gcd/{first}/{second}")
    public int gcd(@PathVariable int first,@PathVariable int second) {
        int a=0;
        while(true) {
            a= first % second;
            first=second;
            second=a;
            if(a==0){
                break;
            }
        }
        return first;

    }

    @GetMapping("/lcm/{first}/{second}")
    public int lcm(@PathVariable int first,@PathVariable int second) {
        int a=0;
        int i=first*second;
        while(true) {
            a= first % second;
            first=second;
            second=a;
            if(a==0){
                break;
            }
        }

        return i/first;

    }

    @GetMapping("/leapyear/{year}")
    public boolean leapyear(@PathVariable int year) {
        if((year%4==0 && year%100!=0)||year%400==0){
            return true;
        }
        return false;
    }

    @GetMapping("/bmi/{height}/{weight}")
    public double bmi(@PathVariable double height,@PathVariable double weight) {
        return weight/Math.pow((height/100),2);
    }

    @GetMapping("/count/{string}")
    public Map<Character,Integer> count(@PathVariable String string) {
        Map<Character,Integer> fin=new HashMap<>();
        StringBuilder res=new StringBuilder(string);
        for(int i=0;i<string.length();i++){
            int count=0;
            for(int j=0;j<string.length();j++){
                if(res.charAt(i)==res.charAt(j)){
                    count++;
                }
            }
            fin.put(res.charAt(i),count);
        }
        return fin;

    }

    @GetMapping("/counteven")
    public List<Integer> counteven(@RequestParam List<Integer> numbers) {
        List<Integer> res=new ArrayList<>();
        for(int number : numbers){
            if(number%2==0){
                res.add(number);
            }
        }
        return res;

    }

    @GetMapping("/countodd")
    public List<Integer> countodd(@RequestParam List<Integer> numbers) {
        List<Integer> res=new ArrayList<>();
        for(int number : numbers){
            if(number%2==1){
                res.add(number);
            }
        }
        return res;

    }

    @GetMapping("/capital")
    public String capital(@RequestParam String string) {
        String[] words=string.split("\\s+");
        for(int i=0;i<words.length;i++){
            words[i]= words[i].substring(0,1).toUpperCase()+words[i].substring(1);
        }
        String fin = "";
        for(int i=0;i<words.length;i++){
           fin=fin+words[i]+' ';
        }
        return fin;

    }

    @GetMapping("/emailformat/{email}")
    public boolean emailformat(@PathVariable String email) {
        return email.contains("@") && email.contains(".");
    }

    @GetMapping("/passwordStrength/{password}")
    public boolean passwordStrength(@PathVariable String password) {
        boolean isdigit=false;
        boolean isUpper=false;
        for(int i=0;i<password.length();i++){
            if(password.length()<8){
                return false;
            }
            char c=password.charAt(i);
            if(Character.isUpperCase(c)){
                isUpper=true;
            }
            if(Character.isDigit(c)){
                isdigit=true;
            }
        }
        return isdigit && isUpper;
    }

    @GetMapping("/multitable/{number}")
    public List<String> multitable(@PathVariable int number) {
        int sum=0;
        List<String>res=new ArrayList<>();
        for(int i=1;i<11;i++){
            res.add(number +"*"+i+"="+number*i);
        }
        return res;
    }
    @GetMapping("/circle/{radius}")
    public double circle(@PathVariable int radius) {
        return Math.PI*Math.pow(radius,2);
    }
    @GetMapping("/rectangle/{length}/{width}")
    public double rectangle(@PathVariable int length,@PathVariable int width) {
        return 2*length+2*width;
    }


    @GetMapping("/uppercase/{string}")
    public String uppercase(@PathVariable String string) {
        return string.toUpperCase();
    }

    @GetMapping("/lowercase/{string}")
    public String lowercase(@PathVariable String string) {
        return string.toLowerCase();
    }
    @GetMapping("/spaces")
    public String spaces(@RequestParam String string) {
        String[] a=string.split(" ");
        String result="";
        for(int i=0;i<a.length;i++){
            result=result+a[i];
        }
        return result;
    }

    @GetMapping("/integercount/{number}")
    public int integercount(@PathVariable int number) {
        int count=0;
        number=Math.abs(number);
        while(number!=0){
            number=number/10;
            count++;
        }
        return count;
    }

    @GetMapping("/sqrt/{number}")
    public double sqrt(@PathVariable int number) {
        return Math.sqrt(number);

    }

    @GetMapping("/anagrams/{first}/{second}")
    public boolean anagrams(@PathVariable String first,@PathVariable String second) {
        if(first.length()!=second.length()){ return false; }

        char[] f=first.toCharArray();
        char[] s=second.toCharArray();
        Arrays.sort(f);
        Arrays.sort(s);
        return Arrays.equals(f,s);
    }

    @GetMapping("/merge")
    public List<Integer> merge(@RequestParam List<Integer> first,@RequestParam List<Integer> second) {
        List<Integer> result=new ArrayList<>();
        result.addAll(first);
        result.addAll(second);
        return result;
    }

    @GetMapping("/unique/{string}")
    public Set<Character> unique(@PathVariable String string) {
        Set<Character> res=new HashSet<>();
        for(int i=0;i<string.length();i++){
            res.add(string.charAt(i));
        }
        return res;
    }

    @GetMapping("/procentage/{first}/{second}")
    public double procentage(@PathVariable int first,@PathVariable int second) {
        return (first/second)*100;
    }

    @GetMapping("/diffdate/{first}/{second}")
    public long  diffdate(@PathVariable LocalDate first, @PathVariable LocalDate second) {
        return Math.abs(ChronoUnit.DAYS.between(first,second));
    }











}

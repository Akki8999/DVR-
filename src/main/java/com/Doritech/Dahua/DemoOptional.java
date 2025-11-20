package com.Doritech.Dahua;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class DemoOptional {


    public static void main(String[] args) {




        List<String> names = List.of("Aakash", "Raj", "Neha");

       /* Optional<String> longest = names.stream()
                .max(Comparator.comparing(String::length));
*/
        Optional<String> longest = Optional.empty();


       Optional<String> test = names.stream().max(Comparator.comparing(String::length));


       Optional<String> test1 = names.stream()
               .collect(Collectors.maxBy(Comparator.comparing(String::length)));



        Map<Character, Optional<String>> longestByFirstLetter = names.stream()
                .collect(Collectors.groupingBy(
                        name -> name.charAt(0), // group by first letter
                        Collectors.maxBy(Comparator.comparing(String::length))
                ));



        Map<Character, Optional<String>> grup = names.stream()
                .collect(Collectors.groupingBy(
                        name -> name.charAt(0),
                        Collectors.maxBy(Comparator.comparing(String::length))
                ));



        Optional<String > hu = names.stream().max(Comparator.comparing(String::length).reversed());


Map<Character,Optional<String>>  ln = names.stream()


        .collect(Collectors.groupingBy(

                name1 -> name1.charAt(0),
                Collectors.maxBy(Comparator.comparing(String::length))

                ));




















        Map<Character,Optional<String>  > longestUsingCollect = names.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        name -> name.charAt(0),
                        java.util.stream.Collectors.mapping(
                                name -> name, Collectors.maxBy(Comparator.comparing(String::length))
                        )
                ));



        longest.ifPresentOrElse(name -> System.out.println("Longest name: " ),()->testing(" if present or else executed"));



longest.ifPresent(name -> System.out.println("Longest name: " + name));

        

    }



    static void testing(String Source){
        System.out.println("Source ="+Source );
    }
}

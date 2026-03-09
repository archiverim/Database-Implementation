build: DatabaseMethods.class

DatabaseMethods.class: DatabaseMethods.java
	javac DatabaseMethods.java

run: DatabaseMethods.class
	java -cp .:mssql-jdbc-11.2.0.jre11.jar DatabaseMethods

clean:
	rm DatabaseMethods.class

clean:
	@rm -rf build

run: clean
	@javac Main.java app/*.java -d build
	@java -cp build Main

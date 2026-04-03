Test maps for CPT102 CW1.1 Part 1

Provided maps (from assignment appendix):
1. map1.txt: Single-lane corridor swap (impossible) -> expected result: -1
2. map2.txt: Four-way intersection (possible, makespan=5) -> expected result: 5
3. map3.txt: Parking bay (possible, makespan=7) -> expected result: 7
4. map4.txt: Side-room staging (possible, makespan=6) -> expected result: 6
5. map5.txt: Sealed target chamber (impossible) -> expected result: -1

Additional custom maps:
6. map6.txt: Extended single-lane corridor swap (impossible) -> expected result: -1
7. map7.txt: Simple parallel movement (possible, makespan=2) -> expected result: 2

Note: All maps are rectangular grids with symbols:
# = wall
. = free cell
A = start position of Robot A
B = start position of Robot B
a = target of Robot A
b = target of Robot B

The solve(String[] map, int T) method should be called with T sufficiently large (e.g., 100) to allow search.
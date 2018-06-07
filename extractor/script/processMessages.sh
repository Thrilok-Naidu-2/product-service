#!/bin/bash

for i in `grep -l '<CHARTYP>0<' *`; do mv $i colour_${i};done
for i in `grep -l '<CHARTYP>1<' *`; do mv $i psize_${i};done
for i in `grep -l '<CHARTYP>2<' *`; do mv $i ssize_${i};done
for i in `grep -l '<CHARTYP>3<' *`; do mv $i attr_${i};done
for i in `ls`; do cat $i | xmllint --format - > formatted_$i ;done

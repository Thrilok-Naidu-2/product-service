# Product Extractor

## Product

Product data received in I0016 messages.

### Data

#### Useful Queries

Finding the most used Product Colours:
```
db.getCollection('Product').aggregate([{$group : {_id : "$colourCode", sum : {$sum : 1}}}, {$sort : {"sum" : -1}}])
```

Finding the most used Product Primary Sizes:
```
db.getCollection('Product').aggregate([{$group : {_id : {"primarySizeRange" : "$legacySize.primarySizeRange","primarySizeIndex" : "$legacySize.primarySizeIndex"}, sum : {$sum : 1}}}, {$sort : {"sum" : -1}}])
```

Finding the most used Product Secondary Sizes:
```
db.getCollection('Product').aggregate([{$group : {_id : {"secondarySizeRange" : "$legacySize.secondarySizeRange","secondarySizeIndex" : "$legacySize.secondarySizeIndex"}, sum : {$sum : 1}}}, {$sort : {"sum" : -1}}])
```

## Reference Data

Product Reference Data received in I0022 messages.

Has 4 types:
- Colour
- Primary Size
- Secondary Size
- Special Atttributes (we ignore these at the moment)

### Data

### MQ Messages

The production messages are backed up in blob store and can be downloaded from there.

When downloaded, launching the `extractor/script/processMessages.sh` script from the directory where the files are stored can help to identify the different type of messages and format them to be more readable.

Note: at the time of writing there are 2 MQ messages for each type, but those are semantically the same, so either can be used. This duplication is considered to be a middleware bug and should be resolved later.

#### Useful Queries

Finding duplicate range codes:
```
db.getCollection('ProductPrimarySize').aggregate([{$unwind : "$ranges"}, {$group : {_id : {rangeCode : "$ranges.rangeCode"}, count : {$sum : 1}}}, {$sort : {count : -1}}, {$match : {count : {$gt : 1}}}])
db.getCollection('ProductSecondarySize').aggregate([{$unwind : "$ranges"}, {$group : {_id : {rangeCode : "$ranges.rangeCode"}, count : {$sum : 1}}}, {$sort : {count : -1}}, {$match : {count : {$gt : 1}}}])
```

Finding duplicate rangeCode - sizeIndex pairs:
```
db.getCollection('ProductPrimarySize').aggregate([{$unwind : "$ranges"}, {$unwind : "$ranges.sizes"}, {$group : {_id : {rangeCode : "$ranges.rangeCode", index : "$ranges.sizes.index"}, count : {$sum : 1}}}, {$sort : {count : -1}}, {$match : {count : {$gt : 1}}}])
db.getCollection('ProductSecondarySize').aggregate([{$unwind : "$ranges"}, {$unwind : "$ranges.sizes"}, {$group : {_id : {rangeCode : "$ranges.rangeCode", index : "$ranges.sizes.index"}, count : {$sum : 1}}}, {$sort : {count : -1}}, {$match : {count : {$gt : 1}}}])
```

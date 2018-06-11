# Product Extractor

## Product

Product data received in I0016 messages.

### Update/Delete Logic
* Receive message and parse for articles in KafkaMessageHandler.
* Collect all productIds and run exists check in db. 
    * If any product is **not** in db we will process message.
    * If any product has a **later or same timestamp** than product in db we will process message.
* If both above checks are false - we **will not process** the xml message.
* If any check was true - we process message. First check for deletion.
    * If any article gives `ParserUtils.articleShouldBeDeletedByStatus` as true then we will run through the Deletion handler.
        * Creation status 08.  Set in ProductConstants.
    * If all articles should be saved by creationStatus then we continue to Update handler. 
* DeletionHandler - parses each product in message, checks if should be deleted, collects the productIds and deletes them all at once.
    * _TODO_ deletion events to go here.
* UpdateHandler - First runs `i0016UpdateParser.parseMessage` to get all products from the message.
* The i0016Parser contains further checks on saving the product or not - isArticleToUpdate()
    * articleShouldBeSavedByCreationStatus - 03 to 07
    * articleShouldBeSavedByInternationalArticleNumber - any ean has an International Article number
    * articleWithValidArticleNoShouldBeSaved - not null and digits only
    * isArticleCategoryToProcess - 00, 02, 10
* If any of these checks fail, output `Product should not be saved due to filters.` and continue to next product.
* Once all message is parsed, end up with a list of Products. 
* The UpdateHandler now processes each product, checking against db and updating only if timestamp is same or later. 
* After saving the product, events are processed.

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

### MQ Messages

The production messages are backed up in blob store and can be downloaded from there.

When downloaded, launching the `extractor/script/processMessages.sh` script from the directory where the files are stored can help to identify the different type of messages and format them to be more readable.

Note: at the time of writing there are 2 MQ messages for each type, but those are semantically the same, so either can be used. This duplication is considered to be a middleware bug and should be resolved later.

### Data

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

## I0022 Reconciliation

Not full procedure, just hints that can be helpful.

Creating temporary indexes that help the queries.
```
db.Product.createIndex({"legacySize.primarySizeIndex" : 1, "size.primarySizeDesc" : 1}, {background : true})
db.Product.createIndex({"legacySize.primarySizeIndex" : 1, "size.primarySizePosition" : 1}, {background : true})
db.Product.createIndex({"legacySize.secondarySizeIndex" : 1, "size.secondarySizeDesc" : 1}, {background : true})
db.Product.createIndex({"legacySize.secondarySizeIndex" : 1, "size.secondarySizePosition" : 1}, {background : true})
```

Checking all Product fields, that should be set, are set to I0022 mapped data. The results for these queries should be `0`.
```
db.Product.find({"legacySize.primarySizeIndex" : {$exists : true}, "size.primarySizeDesc" : {$exists : false}}).count()
db.Product.find({"legacySize.primarySizeIndex" : {$exists : true}, "size.primarySizeDesc" : "NotDefined"}).count()
db.Product.find({"legacySize.primarySizeIndex" : {$exists : true}, "size.primarySizePosition" : {$exists : false}}).count()
db.Product.find({"legacySize.primarySizeIndex" : {$exists : true}, "size.primarySizePosition" : -1}).count()

db.Product.find({"legacySize.secondarySizeIndex" : {$exists : true}, "size.secondarySizeDesc" : {$exists : false}}).count()
db.Product.find({"legacySize.secondarySizeIndex" : {$exists : true}, "size.secondarySizeDesc" : "NotDefined"}).count()
db.Product.find({"legacySize.secondarySizeIndex" : {$exists : true}, "size.secondarySizePosition" : {$exists : false}}).count()
db.Product.find({"legacySize.secondarySizeIndex" : {$exists : true}, "size.secondarySizePosition" : -1}).count()
```

Dropping temporary indexes.
```
db.Product.dropIndex({"legacySize.primarySizeIndex" : 1, "size.primarySizeDesc" : 1})
db.Product.dropIndex({"legacySize.primarySizeIndex" : 1, "size.primarySizePosition" : 1})
db.Product.dropIndex({"legacySize.secondarySizeIndex" : 1, "size.secondarySizeDesc" : 1})
db.Product.dropIndex({"legacySize.secondarySizeIndex" : 1, "size.secondarySizePosition" : 1})
```
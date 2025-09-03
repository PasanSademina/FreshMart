
async function test() {
    
    const produname = "gova";
    const productcat = 1;
    
    const product = {
        produname:produname,
        productcat:productcat
    };
    
    const prod = JSON.stringify(product);
    
    const response = await fetch("test",{
        method : "POST",
        body:prod,
        headers : {
            "Content-Type":"application/josn"
        }
    });
}
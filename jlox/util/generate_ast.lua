-- infile Format:
-- return {
--   [subclass name] = {
--     "[attribute type] [attribute name]",
--     ...
--   },
--   ...
-- }

if #arg ~= 3 then
  print("Usage: generate_ast [base class] [infile] [outfile]")
  os.exit(64)
end

local baseClassName = arg[1]
local infile = dofile(arg[2])
local outfile = assert(io.open(arg[3], "w"))

function generate_classes()
  code = ("abstract class %s {\n"):format(baseClassName) 

  code = code .. ("\tabstract <T> T accept(%sVisitor<T> visitor);\n\n"):format(baseClassName)

  for className, classAttributes in pairs(infile) do
    -- Begin class definition
    code = code .. ("\tstatic class %s extends %s {\n"):format(tostring(className), tostring(baseClassName))

    -- Generate attributes
    for i, attribute in ipairs(classAttributes) do
      code = code .. ("\t\tfinal %s;\n"):format(tostring(attribute))
    end

    code = code .. ("\n")

    -- Generate constructor
    code = code .. ("\t\tpublic %s("):format(className)
    for i, attribute in ipairs(classAttributes) do 
      if i == (#classAttributes) then
        code = code .. tostring(attribute) .. ") {\n"
      else
        code = code .. tostring(attribute) .. ", " 
      end
    end

    for i, attribute in ipairs(classAttributes) do
      local attributeFields = {}
      for field in attribute:gmatch("%S+") do
        attributeFields[#attributeFields + 1] = field
      end
      code = code .. ("\t\t\tthis.%s = %s;\n"):format(attributeFields[2], attributeFields[2])
    end
    code = code .. "\t\t}\n"

    -- Generate accept method
    code = code .. ("\n\t\t<T> T accept(%sVisitor<T> visitor) {"):format(baseClassName)
    code = code .. ("\n\t\t\treturn visitor.visit%s(this);"):format(className)
    code = code .. ("\n\t\t}\n")

    code = code .. "\t}\n\n"
    -- End class definition
  end

  -- Generate visitor interface
  code = code .. ("\tinterface %sVisitor<T> {\n"):format(baseClassName);
  for className, classAttributes in pairs(infile) do
    code = code .. ("\t\tT visit%s(%s %s);\n"):format(className, className, className:lower())
  end

  code = code .. "\t}\n"
  -- End visitor interface

  code = code .. "}"

  return code
end

outfile:write(generate_classes())
outfile:close()
os.exit(0)
